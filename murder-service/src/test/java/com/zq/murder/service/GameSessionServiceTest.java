package com.zq.murder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.murder.common.enums.DMStatus;
import com.zq.murder.common.enums.SessionStatus;
import com.zq.murder.common.exception.BusinessException;
import com.zq.murder.dao.mapper.DMMapper;
import com.zq.murder.dao.mapper.GameSessionMapper;
import com.zq.murder.dao.mapper.ScriptMapper;
import com.zq.murder.entity.DM;
import com.zq.murder.entity.GameSession;
import com.zq.murder.entity.dto.SessionDTO;
import com.zq.murder.service.impl.GameSessionServiceImpl;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameSessionServiceTest {

    @Mock
    private GameSessionMapper gameSessionMapper;

    @Mock
    private DMMapper dmMapper;

    @Mock
    private ScriptMapper scriptMapper;

    @Mock
    private PlayerBookingService playerBookingService;

    @InjectMocks
    private GameSessionServiceImpl gameSessionService;

    private GameSession session;
    private SessionDTO sessionDTO;
    private GameSession conflictingSession;

    @BeforeEach
    void setUp() {
        session = new GameSession();
        session.setId(1L);
        session.setStoreId(1L);
        session.setRoomId(1L);
        session.setScriptId(1L);
        session.setSessionDate(LocalDate.now().plusDays(1));
        session.setStartTime(LocalTime.of(14, 0));
        session.setEndTime(LocalTime.of(17, 0));
        session.setDmId(1L);
        session.setPlayerCount(5);
        session.setPricePerPlayer(BigDecimal.valueOf(100));
        session.setTotalPrice(BigDecimal.valueOf(500));
        session.setStatus(SessionStatus.PENDING);

        sessionDTO = new SessionDTO();
        sessionDTO.setStoreId(1L);
        sessionDTO.setRoomId(1L);
        sessionDTO.setScriptId(1L);
        sessionDTO.setSessionDate(LocalDate.now().plusDays(1));
        sessionDTO.setStartTime(LocalTime.of(14, 0));
        sessionDTO.setEndTime(LocalTime.of(17, 0));
        sessionDTO.setDmId(1L);
        sessionDTO.setPlayerCount(5);
        sessionDTO.setPricePerPlayer(BigDecimal.valueOf(100));

        conflictingSession = new GameSession();
        conflictingSession.setId(2L);
        conflictingSession.setRoomId(1L);
        conflictingSession.setDmId(1L);
        conflictingSession.setSessionDate(LocalDate.now().plusDays(1));
        conflictingSession.setStartTime(LocalTime.of(15, 0));
        conflictingSession.setEndTime(LocalTime.of(18, 0));
        conflictingSession.setStatus(SessionStatus.CONFIRMED);
    }

    @Test
    @DisplayName("测试房间时间冲突检测 - 有冲突")
    void testCheckRoomConflict_WhenOverlapping_ShouldReturnTrue() {
        when(gameSessionMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(conflictingSession));

        boolean conflict = gameSessionService.checkRoomConflict(
                1L,
                LocalDate.now().plusDays(1),
                LocalTime.of(14, 0),
                LocalTime.of(17, 0),
                null
        );

        assertTrue(conflict);
    }

    @Test
    @DisplayName("测试房间时间冲突检测 - 无冲突")
    void testCheckRoomConflict_WhenNotOverlapping_ShouldReturnFalse() {
        GameSession nonConflictingSession = new GameSession();
        nonConflictingSession.setRoomId(1L);
        nonConflictingSession.setSessionDate(LocalDate.now().plusDays(1));
        nonConflictingSession.setStartTime(LocalTime.of(18, 0));
        nonConflictingSession.setEndTime(LocalTime.of(21, 0));
        nonConflictingSession.setStatus(SessionStatus.CONFIRMED);

        when(gameSessionMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(nonConflictingSession));

        boolean conflict = gameSessionService.checkRoomConflict(
                1L,
                LocalDate.now().plusDays(1),
                LocalTime.of(14, 0),
                LocalTime.of(17, 0),
                null
        );

        assertFalse(conflict);
    }

    @Test
    @DisplayName("测试DM排班冲突检测 - 有冲突")
    void testCheckDMConflict_WhenOverlapping_ShouldReturnTrue() {
        when(gameSessionMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(conflictingSession));

        boolean conflict = gameSessionService.checkDMConflict(
                1L,
                LocalDate.now().plusDays(1),
                LocalTime.of(14, 0),
                LocalTime.of(17, 0),
                null
        );

        assertTrue(conflict);
    }

    @Test
    @DisplayName("测试DM排班冲突检测 - 无冲突")
    void testCheckDMConflict_WhenNotOverlapping_ShouldReturnFalse() {
        GameSession nonConflictingSession = new GameSession();
        nonConflictingSession.setDmId(1L);
        nonConflictingSession.setSessionDate(LocalDate.now().plusDays(1));
        nonConflictingSession.setStartTime(LocalTime.of(18, 0));
        nonConflictingSession.setEndTime(LocalTime.of(21, 0));
        nonConflictingSession.setStatus(SessionStatus.CONFIRMED);

        when(gameSessionMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(nonConflictingSession));

        boolean conflict = gameSessionService.checkDMConflict(
                1L,
                LocalDate.now().plusDays(1),
                LocalTime.of(14, 0),
                LocalTime.of(17, 0),
                null
        );

        assertFalse(conflict);
    }

    @Test
    @DisplayName("测试开始游戏成功")
    void testStartSession_WhenConfirmed_ShouldSuccess() {
        session.setStatus(SessionStatus.CONFIRMED);
        DM dm = new DM();
        dm.setId(1L);
        dm.setStatus(DMStatus.AVAILABLE);

        when(gameSessionMapper.selectById(1L)).thenReturn(session);
        when(dmMapper.selectById(1L)).thenReturn(dm);
        when(gameSessionMapper.updateById(any(GameSession.class))).thenReturn(1);
        when(dmMapper.updateById(any(DM.class))).thenReturn(1);

        gameSessionService.startSession(1L, 1L);

        verify(gameSessionMapper, times(1)).updateById(any(GameSession.class));
        verify(dmMapper, times(1)).updateById(any(DM.class));
        assertEquals(SessionStatus.IN_PROGRESS, session.getStatus());
        assertEquals(DMStatus.BUSY, dm.getStatus());
    }

    @Test
    @DisplayName("测试开始待确认的游戏失败")
    void testStartSession_WhenPending_ShouldThrowException() {
        session.setStatus(SessionStatus.PENDING);

        when(gameSessionMapper.selectById(1L)).thenReturn(session);

        assertThrows(BusinessException.class, () -> gameSessionService.startSession(1L, 1L));
    }

    @Test
    @DisplayName("测试结束游戏成功")
    void testCompleteSession_WhenInProgress_ShouldSuccess() {
        session.setStatus(SessionStatus.IN_PROGRESS);
        session.setDmId(1L);
        DM dm = new DM();
        dm.setId(1L);
        dm.setStatus(DMStatus.BUSY);
        dm.setTotalSessions(5);

        when(gameSessionMapper.selectById(1L)).thenReturn(session);
        when(dmMapper.selectById(1L)).thenReturn(dm);
        when(gameSessionMapper.updateById(any(GameSession.class))).thenReturn(1);
        when(dmMapper.updateById(any(DM.class))).thenReturn(1);

        gameSessionService.completeSession(1L);

        verify(gameSessionMapper, times(1)).updateById(any(GameSession.class));
        verify(dmMapper, times(1)).updateById(any(DM.class));
        assertEquals(SessionStatus.COMPLETED, session.getStatus());
        assertEquals(DMStatus.AVAILABLE, dm.getStatus());
        assertEquals(6, dm.getTotalSessions());
    }

    @Test
    @DisplayName("测试结束待确认的游戏失败")
    void testCompleteSession_WhenPending_ShouldThrowException() {
        session.setStatus(SessionStatus.PENDING);

        when(gameSessionMapper.selectById(1L)).thenReturn(session);

        assertThrows(BusinessException.class, () -> gameSessionService.completeSession(1L));
    }

    @Test
    @DisplayName("测试取消场次成功")
    void testCancelSession_WhenPending_ShouldSuccess() {
        session.setStatus(SessionStatus.PENDING);

        when(gameSessionMapper.selectById(1L)).thenReturn(session);
        when(gameSessionMapper.updateById(any(GameSession.class))).thenReturn(1);

        gameSessionService.cancelSession(1L);

        verify(gameSessionMapper, times(1)).updateById(any(GameSession.class));
        assertEquals(SessionStatus.CANCELLED, session.getStatus());
    }

    @Test
    @DisplayName("测试取消已完成的场次失败")
    void testCancelSession_WhenCompleted_ShouldThrowException() {
        session.setStatus(SessionStatus.COMPLETED);

        when(gameSessionMapper.selectById(1L)).thenReturn(session);

        assertThrows(BusinessException.class, () -> gameSessionService.cancelSession(1L));
    }

    @Test
    @DisplayName("测试场次不存在时获取失败")
    void testGetSessionById_WhenNotExists_ShouldThrowException() {
        when(gameSessionMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> gameSessionService.getSessionById(999L));
    }
}
