package com.zq.murder.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zq.murder.common.enums.DMStatus;
import com.zq.murder.common.enums.SessionStatus;
import com.zq.murder.common.exception.BusinessException;
import com.zq.murder.dao.mapper.DMMapper;
import com.zq.murder.dao.mapper.GameSessionMapper;
import com.zq.murder.dao.mapper.ScriptMapper;
import com.zq.murder.entity.DM;
import com.zq.murder.entity.GameSession;
import com.zq.murder.entity.PlayerBooking;
import com.zq.murder.entity.Script;
import com.zq.murder.entity.dto.SessionDTO;
import com.zq.murder.service.GameSessionService;
import com.zq.murder.service.PlayerBookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GameSessionServiceImpl extends ServiceImpl<GameSessionMapper, GameSession> implements GameSessionService {

    private final DMMapper dmMapper;
    private final ScriptMapper scriptMapper;
    private final PlayerBookingService playerBookingService;

    @Override
    public Page<GameSession> getSessions(int current, int size, Long storeId, Long roomId, LocalDate date) {
        Page<GameSession> page = new Page<>(current, size);
        LambdaQueryWrapper<GameSession> wrapper = new LambdaQueryWrapper<>();

        if (storeId != null) {
            wrapper.eq(GameSession::getStoreId, storeId);
        }
        if (roomId != null) {
            wrapper.eq(GameSession::getRoomId, roomId);
        }
        if (date != null) {
            wrapper.eq(GameSession::getSessionDate, date);
        }

        wrapper.orderByDesc(GameSession::getSessionDate)
                .orderByAsc(GameSession::getStartTime);

        return this.page(page, wrapper);
    }

    @Override
    public GameSession getSessionById(Long id) {
        GameSession session = this.getById(id);
        if (session == null) {
            throw new BusinessException(404, "场次不存在");
        }
        return session;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GameSession createSession(SessionDTO sessionDTO) {
        validateSessionDTO(sessionDTO);

        if (checkRoomConflict(sessionDTO.getRoomId(), sessionDTO.getSessionDate(),
                sessionDTO.getStartTime(), sessionDTO.getEndTime(), null)) {
            throw new BusinessException("房间时间冲突，该时段已被预约");
        }

        if (sessionDTO.getDmId() != null && checkDMConflict(sessionDTO.getDmId(), sessionDTO.getSessionDate(),
                sessionDTO.getStartTime(), sessionDTO.getEndTime(), null)) {
            throw new BusinessException("DM 排班冲突，该时段已有安排");
        }

        GameSession session = new GameSession();
        BeanUtils.copyProperties(sessionDTO, session);
        session.setStatus(SessionStatus.PENDING);

        if (session.getTotalPrice() == null && session.getPricePerPlayer() != null && session.getPlayerCount() != null) {
            session.setTotalPrice(session.getPricePerPlayer().multiply(BigDecimal.valueOf(session.getPlayerCount())));
        }

        this.save(session);

        checkScriptWarning(session.getScriptId());

        log.info("创建场次成功: id={}, storeId={}, roomId={}", session.getId(), session.getStoreId(), session.getRoomId());
        return session;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GameSession updateSession(Long id, SessionDTO sessionDTO) {
        GameSession existingSession = getSessionById(id);

        if (!SessionStatus.PENDING.equals(existingSession.getStatus())) {
            throw new BusinessException("只有待确认的场次可以修改");
        }

        validateSessionDTO(sessionDTO);

        if (checkRoomConflict(sessionDTO.getRoomId(), sessionDTO.getSessionDate(),
                sessionDTO.getStartTime(), sessionDTO.getEndTime(), id)) {
            throw new BusinessException("房间时间冲突，该时段已被预约");
        }

        if (sessionDTO.getDmId() != null && checkDMConflict(sessionDTO.getDmId(), sessionDTO.getSessionDate(),
                sessionDTO.getStartTime(), sessionDTO.getEndTime(), id)) {
            throw new BusinessException("DM 排班冲突，该时段已有安排");
        }

        BeanUtils.copyProperties(sessionDTO, existingSession, "id", "createdAt", "status");
        this.updateById(existingSession);

        log.info("更新场次成功: id={}", id);
        return existingSession;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelSession(Long id) {
        GameSession session = getSessionById(id);

        if (SessionStatus.COMPLETED.equals(session.getStatus())) {
            throw new BusinessException("已完成的场次无法取消");
        }
        if (SessionStatus.IN_PROGRESS.equals(session.getStatus())) {
            throw new BusinessException("进行中的场次无法取消");
        }

        session.setStatus(SessionStatus.CANCELLED);
        this.updateById(session);

        log.info("取消场次成功: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startSession(Long id, Long dmId) {
        GameSession session = getSessionById(id);

        if (!SessionStatus.CONFIRMED.equals(session.getStatus())) {
            throw new BusinessException("只有已确认的场次可以开始");
        }

        if (dmId != null) {
            if (checkDMConflict(dmId, session.getSessionDate(), session.getStartTime(), session.getEndTime(), id)) {
                throw new BusinessException("DM 排班冲突");
            }
            session.setDmId(dmId);

            DM dm = dmMapper.selectById(dmId);
            if (dm != null) {
                dm.setStatus(DMStatus.BUSY);
                dmMapper.updateById(dm);
            }
        }

        session.setStatus(SessionStatus.IN_PROGRESS);
        this.updateById(session);

        log.info("开始场次: id={}, dmId={}", id, dmId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeSession(Long id) {
        GameSession session = getSessionById(id);

        if (!SessionStatus.IN_PROGRESS.equals(session.getStatus())) {
            throw new BusinessException("只有进行中的场次可以结束");
        }

        session.setStatus(SessionStatus.COMPLETED);
        this.updateById(session);

        if (session.getDmId() != null) {
            DM dm = dmMapper.selectById(session.getDmId());
            if (dm != null) {
                dm.setStatus(DMStatus.AVAILABLE);
                dm.setTotalSessions(dm.getTotalSessions() != null ? dm.getTotalSessions() + 1 : 1);
                dmMapper.updateById(dm);
            }
        }

        log.info("结束场次: id={}", id);
    }

    @Override
    public List<GameSession> getTodaySessionsByDM(Long dmId) {
        LocalDate today = LocalDate.now();
        return this.list(new LambdaQueryWrapper<GameSession>()
                .eq(GameSession::getDmId, dmId)
                .eq(GameSession::getSessionDate, today)
                .in(GameSession::getStatus, SessionStatus.PENDING, SessionStatus.CONFIRMED, SessionStatus.IN_PROGRESS)
                .orderByAsc(GameSession::getStartTime));
    }

    @Override
    public List<GameSession> getSessionsByPlayer(Long playerId) {
        List<PlayerBooking> bookings = playerBookingService.getBookingsByPlayer(playerId, 1, 1000).getRecords();
        List<Long> sessionIds = bookings.stream().map(PlayerBooking::getSessionId).toList();
        
        if (sessionIds.isEmpty()) {
            return List.of();
        }
        
        return this.list(new LambdaQueryWrapper<GameSession>()
                .in(GameSession::getId, sessionIds)
                .orderByDesc(GameSession::getSessionDate));
    }

    @Override
    public boolean checkRoomConflict(Long roomId, LocalDate date, LocalTime startTime, LocalTime endTime, Long excludeSessionId) {
        LambdaQueryWrapper<GameSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GameSession::getRoomId, roomId)
                .eq(GameSession::getSessionDate, date)
                .in(GameSession::getStatus, SessionStatus.PENDING, SessionStatus.CONFIRMED, SessionStatus.IN_PROGRESS);

        if (excludeSessionId != null) {
            wrapper.ne(GameSession::getId, excludeSessionId);
        }

        List<GameSession> sessions = this.list(wrapper);

        for (GameSession session : sessions) {
            if (isTimeOverlapping(startTime, endTime, session.getStartTime(), session.getEndTime())) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean checkDMConflict(Long dmId, LocalDate date, LocalTime startTime, LocalTime endTime, Long excludeSessionId) {
        if (dmId == null) {
            return false;
        }

        LambdaQueryWrapper<GameSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GameSession::getDmId, dmId)
                .eq(GameSession::getSessionDate, date)
                .in(GameSession::getStatus, SessionStatus.PENDING, SessionStatus.CONFIRMED, SessionStatus.IN_PROGRESS);

        if (excludeSessionId != null) {
            wrapper.ne(GameSession::getId, excludeSessionId);
        }

        List<GameSession> sessions = this.list(wrapper);

        for (GameSession session : sessions) {
            if (isTimeOverlapping(startTime, endTime, session.getStartTime(), session.getEndTime())) {
                return true;
            }
        }

        return false;
    }

    private boolean isTimeOverlapping(LocalTime start1, LocalTime end1, LocalTime start2, LocalTime end2) {
        return !(end1.isBefore(start2) || start1.isAfter(end2));
    }

    private void validateSessionDTO(SessionDTO dto) {
        if (dto.getSessionDate() == null || dto.getSessionDate().isBefore(LocalDate.now())) {
            throw new BusinessException("场次日期不能是过去的日期");
        }
        if (dto.getEndTime() != null && dto.getStartTime() != null 
                && dto.getEndTime().isBefore(dto.getStartTime())) {
            throw new BusinessException("结束时间不能早于开始时间");
        }
    }

    private void checkScriptWarning(Long scriptId) {
        Script script = scriptMapper.selectById(scriptId);
        if (script == null) {
            return;
        }

        boolean tearWarning = script.getTearIndex() != null && script.getTearIndex() >= 4;
        boolean horrorWarning = script.getHorrorIndex() != null && script.getHorrorIndex() >= 4;

        if (tearWarning || horrorWarning) {
            StringBuilder warning = new StringBuilder("预警提示：");
            if (tearWarning) {
                warning.append("催泪指数较高（").append(script.getTearIndex()).append("分）");
            }
            if (horrorWarning) {
                if (tearWarning) warning.append("，");
                warning.append("恐怖指数较高（").append(script.getHorrorIndex()).append("分）");
            }
            log.warn(warning.toString());
        }
    }
}
