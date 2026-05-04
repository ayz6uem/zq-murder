package com.zq.murder.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.murder.entity.PlayerBooking;

import java.util.List;

public interface PlayerBookingService {

    Page<PlayerBooking> getBookingsByPlayer(Long playerId, int current, int size);

    Page<PlayerBooking> getBookingsBySession(Long sessionId, int current, int size);

    PlayerBooking getBookingById(Long id);

    PlayerBooking createBooking(PlayerBooking booking);

    PlayerBooking updateBooking(Long id, PlayerBooking booking);

    void cancelBooking(Long id, Long playerId);

    void checkInBooking(Long id);

    List<PlayerBooking> getBookingsBySessionList(Long sessionId);

    boolean hasPlayerBookedSession(Long playerId, Long sessionId);
}
