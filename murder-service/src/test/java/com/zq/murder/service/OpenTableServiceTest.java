package com.zq.murder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.murder.common.enums.OpenTableStatus;
import com.zq.murder.common.enums.SessionStatus;
import com.zq.murder.common.exception.BusinessException;
import com.zq.murder.dao.mapper.GameSessionMapper;
import com.zq.murder.dao.mapper.OpenTableMapper;
import com.zq.murder.entity.GameSession;
import com.zq.murder.entity.OpenTable;
import com.zq.murder.entity.PlayerBooking;
import com.zq.murder.entity.dto.OpenTableDTO;
import com.zq.murder.service.impl.OpenTableServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OpenTableServiceTest {

    @Mock
    private OpenTableMapper openTableMapper;

    @Mock
    private GameSessionMapper gameSessionMapper;

    @Mock
    private PlayerBookingService playerBookingService;

    @InjectMocks
    private OpenTableServiceImpl openTableService;

    private OpenTable openTable;
    private OpenTableDTO openTableDTO;

    @BeforeEach
    void setUp() {
        openTable = new OpenTable();
        openTable.setId(1L);
        openTable.setStoreId(1L);
        openTable.setScriptId(1L);
        openTable.setSessionDate(LocalDate.now().plusDays(1));
        openTable.setStartTime(LocalTime.of(14, 0));
        openTable.setCurrentPlayers(2);
        openTable.setNeededPlayers(5);
        openTable.setPricePerPlayer(BigDecimal.valueOf(100));
        openTable.setStatus(OpenTableStatus.RECRUITING);

        openTableDTO = new OpenTableDTO();
        openTableDTO.setStoreId(1L);
        openTableDTO.setScriptId(1L);
        openTableDTO.setSessionDate(LocalDate.now().plusDays(1));
        openTableDTO.setStartTime(LocalTime.of(14, 0));
        openTableDTO.setCurrentPlayers(2);
        openTableDTO.setNeededPlayers(5);
        openTableDTO.setPricePerPlayer(BigDecimal.valueOf(100));
    }

    @Test
    @DisplayName("测试拼场满员自动关闭")
    void testCheckAndCloseIfFull_WhenFull_ShouldCloseRecruiting() {
        openTable.setCurrentPlayers(5);
        openTable.setNeededPlayers(5);
        openTable.setStatus(OpenTableStatus.RECRUITING);

        when(openTableMapper.selectById(1L)).thenReturn(openTable);
        when(openTableMapper.updateById(any(OpenTable.class))).thenReturn(1);

        openTableService.checkAndCloseIfFull(1L);

        verify(openTableMapper, times(1)).updateById(any(OpenTable.class));
        assertEquals(OpenTableStatus.FULL, openTable.getStatus());
    }

    @Test
    @DisplayName("测试拼场未满员时不关闭")
    void testCheckAndCloseIfFull_WhenNotFull_ShouldNotClose() {
        openTable.setCurrentPlayers(3);
        openTable.setNeededPlayers(5);
        openTable.setStatus(OpenTableStatus.RECRUITING);

        when(openTableMapper.selectById(1L)).thenReturn(openTable);

        openTableService.checkAndCloseIfFull(1L);

        verify(openTableMapper, never()).updateById(any(OpenTable.class));
        assertEquals(OpenTableStatus.RECRUITING, openTable.getStatus());
    }

    @Test
    @DisplayName("测试加入拼场成功")
    void testJoinOpenTable_WhenNotFull_ShouldSuccess() {
        when(openTableMapper.selectById(1L)).thenReturn(openTable);
        when(openTableMapper.updateById(any(OpenTable.class))).thenReturn(1);
        doNothing().when(playerBookingService).createBooking(any(PlayerBooking.class));

        openTableService.joinOpenTable(1L, 1L, "测试玩家", "13800138000", "角色A");

        verify(openTableMapper, times(1)).updateById(any(OpenTable.class));
        verify(playerBookingService, times(1)).createBooking(any(PlayerBooking.class));
        assertEquals(3, openTable.getCurrentPlayers());
    }

    @Test
    @DisplayName("测试加入已满拼场失败")
    void testJoinOpenTable_WhenFull_ShouldThrowException() {
        openTable.setCurrentPlayers(5);
        openTable.setNeededPlayers(5);
        openTable.setStatus(OpenTableStatus.FULL);

        when(openTableMapper.selectById(1L)).thenReturn(openTable);

        assertThrows(BusinessException.class, () -> 
                openTableService.joinOpenTable(1L, 1L, "测试玩家", "13800138000", "角色A"));
    }

    @Test
    @DisplayName("测试加入已关闭拼场失败")
    void testJoinOpenTable_WhenClosed_ShouldThrowException() {
        openTable.setStatus(OpenTableStatus.CANCELLED);

        when(openTableMapper.selectById(1L)).thenReturn(openTable);

        assertThrows(BusinessException.class, () -> 
                openTableService.joinOpenTable(1L, 1L, "测试玩家", "13800138000", "角色A"));
    }

    @Test
    @DisplayName("测试取消拼场成功")
    void testCancelOpenTable_WhenNotStarted_ShouldSuccess() {
        openTable.setSessionId(1L);
        openTable.setStatus(OpenTableStatus.RECRUITING);

        GameSession session = new GameSession();
        session.setId(1L);
        session.setStatus(SessionStatus.PENDING);

        when(openTableMapper.selectById(1L)).thenReturn(openTable);
        when(openTableMapper.updateById(any(OpenTable.class))).thenReturn(1);
        when(gameSessionMapper.selectById(1L)).thenReturn(session);
        when(gameSessionMapper.updateById(any(GameSession.class))).thenReturn(1);

        openTableService.cancelOpenTable(1L, 1L);

        verify(openTableMapper, times(1)).updateById(any(OpenTable.class));
        verify(gameSessionMapper, times(1)).updateById(any(GameSession.class));
        assertEquals(OpenTableStatus.CANCELLED, openTable.getStatus());
    }

    @Test
    @DisplayName("测试取消已开始拼场失败")
    void testCancelOpenTable_WhenStarted_ShouldThrowException() {
        openTable.setStatus(OpenTableStatus.STARTED);

        when(openTableMapper.selectById(1L)).thenReturn(openTable);

        assertThrows(BusinessException.class, () -> 
                openTableService.cancelOpenTable(1L, 1L));
    }

    @Test
    @DisplayName("测试拼场不存在时获取失败")
    void testGetOpenTableById_WhenNotExists_ShouldThrowException() {
        when(openTableMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> openTableService.getOpenTableById(999L));
    }
}
