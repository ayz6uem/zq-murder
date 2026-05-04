package com.zq.murder.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zq.murder.common.enums.OpenTableStatus;
import com.zq.murder.common.enums.SessionStatus;
import com.zq.murder.common.exception.BusinessException;
import com.zq.murder.dao.mapper.GameSessionMapper;
import com.zq.murder.dao.mapper.OpenTableMapper;
import com.zq.murder.entity.GameSession;
import com.zq.murder.entity.OpenTable;
import com.zq.murder.entity.PlayerBooking;
import com.zq.murder.entity.dto.OpenTableDTO;
import com.zq.murder.service.OpenTableService;
import com.zq.murder.service.PlayerBookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OpenTableServiceImpl extends ServiceImpl<OpenTableMapper, OpenTable> implements OpenTableService {

    private final GameSessionMapper gameSessionMapper;
    private final PlayerBookingService playerBookingService;

    @Override
    public Page<OpenTable> getOpenTables(int current, int size, Long storeId, Long scriptId) {
        Page<OpenTable> page = new Page<>(current, size);
        LambdaQueryWrapper<OpenTable> wrapper = new LambdaQueryWrapper<>();

        if (storeId != null) {
            wrapper.eq(OpenTable::getStoreId, storeId);
        }
        if (scriptId != null) {
            wrapper.eq(OpenTable::getScriptId, scriptId);
        }

        wrapper.in(OpenTable::getStatus, OpenTableStatus.RECRUITING, OpenTableStatus.FULL)
                .ge(OpenTable::getSessionDate, LocalDate.now())
                .orderByDesc(OpenTable::getCreatedAt);

        return this.page(page, wrapper);
    }

    @Override
    public OpenTable getOpenTableById(Long id) {
        OpenTable openTable = this.getById(id);
        if (openTable == null) {
            throw new BusinessException(404, "拼场不存在");
        }
        return openTable;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OpenTable createOpenTable(OpenTableDTO openTableDTO, Long creatorId) {
        validateOpenTableDTO(openTableDTO);

        OpenTable openTable = new OpenTable();
        BeanUtils.copyProperties(openTableDTO, openTable);
        openTable.setStatus(OpenTableStatus.RECRUITING);

        GameSession session = createSessionFromOpenTable(openTableDTO);
        gameSessionMapper.insert(session);
        openTable.setSessionId(session.getId());

        this.save(openTable);
        log.info("创建拼场成功: id={}, currentPlayers={}, neededPlayers={}", 
                openTable.getId(), openTable.getCurrentPlayers(), openTable.getNeededPlayers());

        return openTable;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void joinOpenTable(Long openTableId, Long playerId, String playerName, String playerPhone, String character) {
        OpenTable openTable = getOpenTableById(openTableId);

        if (!OpenTableStatus.RECRUITING.equals(openTable.getStatus())) {
            throw new BusinessException("拼场已关闭，无法加入");
        }

        if (openTable.getCurrentPlayers() >= openTable.getNeededPlayers()) {
            throw new BusinessException("拼场已满员");
        }

        openTable.setCurrentPlayers(openTable.getCurrentPlayers() + 1);
        this.updateById(openTable);

        PlayerBooking booking = new PlayerBooking();
        booking.setSessionId(openTable.getSessionId());
        booking.setPlayerId(playerId);
        booking.setPlayerName(playerName);
        booking.setPlayerPhone(playerPhone);
        booking.setCharacterAssigned(character);
        playerBookingService.createBooking(booking);

        log.info("玩家加入拼场: openTableId={}, playerId={}, playerName={}", 
                openTableId, playerId, playerName);

        checkAndCloseIfFull(openTableId);
    }

    @Override
    public void checkAndCloseIfFull(Long openTableId) {
        OpenTable openTable = this.getById(openTableId);
        if (openTable == null) {
            return;
        }

        if (openTable.getCurrentPlayers() >= openTable.getNeededPlayers() 
                && OpenTableStatus.RECRUITING.equals(openTable.getStatus())) {
            openTable.setStatus(OpenTableStatus.FULL);
            this.updateById(openTable);
            log.info("拼场已满员，自动关闭招募: openTableId={}", openTableId);
        }
    }

    @Override
    public void closeOpenTable(Long openTableId) {
        OpenTable openTable = getOpenTableById(openTableId);
        if (OpenTableStatus.RECRUITING.equals(openTable.getStatus())) {
            openTable.setStatus(OpenTableStatus.FULL);
            this.updateById(openTable);
            log.info("手动关闭拼场招募: openTableId={}", openTableId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOpenTable(Long openTableId, Long operatorId) {
        OpenTable openTable = getOpenTableById(openTableId);

        if (OpenTableStatus.STARTED.equals(openTable.getStatus())) {
            throw new BusinessException("拼场已开始，无法取消");
        }

        openTable.setStatus(OpenTableStatus.CANCELLED);
        this.updateById(openTable);

        if (openTable.getSessionId() != null) {
            GameSession session = gameSessionMapper.selectById(openTable.getSessionId());
            if (session != null) {
                session.setStatus(SessionStatus.CANCELLED);
                gameSessionMapper.updateById(session);
            }
        }

        log.info("取消拼场: openTableId={}, operatorId={}", openTableId, operatorId);
    }

    @Override
    public List<OpenTable> getMyOpenTables(Long playerId) {
        return this.list(new LambdaQueryWrapper<OpenTable>()
                .eq(OpenTable::getId, playerId)
                .orderByDesc(OpenTable::getCreatedAt));
    }

    private GameSession createSessionFromOpenTable(OpenTableDTO dto) {
        GameSession session = new GameSession();
        session.setStoreId(dto.getStoreId());
        session.setScriptId(dto.getScriptId());
        session.setSessionDate(dto.getSessionDate());
        session.setStartTime(dto.getStartTime());
        session.setEndTime(dto.getStartTime().plusHours(3));
        session.setPlayerCount(dto.getCurrentPlayers());
        session.setPricePerPlayer(dto.getPricePerPlayer());
        session.setStatus(SessionStatus.PENDING);
        return session;
    }

    private void validateOpenTableDTO(OpenTableDTO dto) {
        if (dto.getSessionDate() == null || dto.getSessionDate().isBefore(LocalDate.now())) {
            throw new BusinessException("场次日期不能是过去的日期");
        }
        if (dto.getSessionDate().equals(LocalDate.now()) 
                && dto.getStartTime() != null 
                && dto.getStartTime().isBefore(LocalTime.now())) {
            throw new BusinessException("开始时间不能早于当前时间");
        }
        if (dto.getCurrentPlayers() < 1) {
            throw new BusinessException("已拼人数不能小于1");
        }
        if (dto.getNeededPlayers() < dto.getCurrentPlayers()) {
            throw new BusinessException("还需人数不能小于已拼人数");
        }
    }
}
