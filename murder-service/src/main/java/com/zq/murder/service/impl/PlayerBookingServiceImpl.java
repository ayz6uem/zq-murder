package com.zq.murder.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zq.murder.common.enums.BookingStatus;
import com.zq.murder.common.exception.BusinessException;
import com.zq.murder.dao.mapper.PlayerBookingMapper;
import com.zq.murder.entity.PlayerBooking;
import com.zq.murder.service.PlayerBookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlayerBookingServiceImpl extends ServiceImpl<PlayerBookingMapper, PlayerBooking> implements PlayerBookingService {

    @Override
    public Page<PlayerBooking> getBookingsByPlayer(Long playerId, int current, int size) {
        Page<PlayerBooking> page = new Page<>(current, size);
        return this.page(page, new LambdaQueryWrapper<PlayerBooking>()
                .eq(PlayerBooking::getPlayerId, playerId)
                .orderByDesc(PlayerBooking::getCreatedAt));
    }

    @Override
    public Page<PlayerBooking> getBookingsBySession(Long sessionId, int current, int size) {
        Page<PlayerBooking> page = new Page<>(current, size);
        return this.page(page, new LambdaQueryWrapper<PlayerBooking>()
                .eq(PlayerBooking::getSessionId, sessionId)
                .orderByAsc(PlayerBooking::getCreatedAt));
    }

    @Override
    public PlayerBooking getBookingById(Long id) {
        PlayerBooking booking = this.getById(id);
        if (booking == null) {
            throw new BusinessException(404, "预约不存在");
        }
        return booking;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PlayerBooking createBooking(PlayerBooking booking) {
        booking.setStatus(BookingStatus.CONFIRMED);
        this.save(booking);
        log.info("创建预约成功: id={}, sessionId={}, playerId={}", 
                booking.getId(), booking.getSessionId(), booking.getPlayerId());
        return booking;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PlayerBooking updateBooking(Long id, PlayerBooking booking) {
        PlayerBooking existingBooking = getBookingById(id);
        booking.setId(id);
        this.updateById(booking);
        log.info("更新预约成功: id={}", id);
        return booking;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelBooking(Long id, Long playerId) {
        PlayerBooking booking = getBookingById(id);
        
        if (!playerId.equals(booking.getPlayerId())) {
            throw new BusinessException(403, "无权取消他人的预约");
        }
        
        if (BookingStatus.CHECKED_IN.equals(booking.getStatus())) {
            throw new BusinessException("已签到的预约无法取消");
        }
        
        booking.setStatus(BookingStatus.CANCELLED);
        this.updateById(booking);
        log.info("取消预约成功: id={}, playerId={}", id, playerId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkInBooking(Long id) {
        PlayerBooking booking = getBookingById(id);
        
        if (!BookingStatus.CONFIRMED.equals(booking.getStatus())) {
            throw new BusinessException("只有已确认的预约可以签到");
        }
        
        booking.setStatus(BookingStatus.CHECKED_IN);
        this.updateById(booking);
        log.info("玩家签到成功: bookingId={}", id);
    }

    @Override
    public List<PlayerBooking> getBookingsBySessionList(Long sessionId) {
        return this.list(new LambdaQueryWrapper<PlayerBooking>()
                .eq(PlayerBooking::getSessionId, sessionId)
                .orderByAsc(PlayerBooking::getCreatedAt));
    }

    @Override
    public boolean hasPlayerBookedSession(Long playerId, Long sessionId) {
        return this.count(new LambdaQueryWrapper<PlayerBooking>()
                .eq(PlayerBooking::getPlayerId, playerId)
                .eq(PlayerBooking::getSessionId, sessionId)
                .in(PlayerBooking::getStatus, BookingStatus.CONFIRMED, BookingStatus.CHECKED_IN)) > 0;
    }
}
