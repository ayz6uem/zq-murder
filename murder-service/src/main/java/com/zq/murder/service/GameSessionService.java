package com.zq.murder.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.murder.entity.GameSession;
import com.zq.murder.entity.dto.SessionDTO;

import java.time.LocalDate;
import java.util.List;

public interface GameSessionService {

    Page<GameSession> getSessions(int current, int size, Long storeId, Long roomId, LocalDate date);

    GameSession getSessionById(Long id);

    GameSession createSession(SessionDTO sessionDTO);

    GameSession updateSession(Long id, SessionDTO sessionDTO);

    void cancelSession(Long id);

    void startSession(Long id, Long dmId);

    void completeSession(Long id);

    List<GameSession> getTodaySessionsByDM(Long dmId);

    List<GameSession> getSessionsByPlayer(Long playerId);

    boolean checkRoomConflict(Long roomId, LocalDate date, java.time.LocalTime startTime, java.time.LocalTime endTime, Long excludeSessionId);

    boolean checkDMConflict(Long dmId, LocalDate date, java.time.LocalTime startTime, java.time.LocalTime endTime, Long excludeSessionId);
}
