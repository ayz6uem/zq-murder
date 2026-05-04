package com.zq.murder.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zq.murder.common.enums.BookingStatus;
import com.zq.murder.common.enums.SessionStatus;
import com.zq.murder.common.enums.YesNoEnum;
import com.zq.murder.common.exception.BusinessException;
import com.zq.murder.dao.mapper.GameSessionMapper;
import com.zq.murder.dao.mapper.PlayerBookingMapper;
import com.zq.murder.dao.mapper.ScriptReviewMapper;
import com.zq.murder.entity.GameSession;
import com.zq.murder.entity.PlayerBooking;
import com.zq.murder.entity.ScriptReview;
import com.zq.murder.entity.dto.ReviewDTO;
import com.zq.murder.service.ScriptReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScriptReviewServiceImpl extends ServiceImpl<ScriptReviewMapper, ScriptReview> implements ScriptReviewService {

    private final PlayerBookingMapper playerBookingMapper;
    private final GameSessionMapper gameSessionMapper;

    @Override
    public Page<ScriptReview> getReviewsByScript(Long scriptId, int current, int size, boolean includeSpoiler) {
        Page<ScriptReview> page = new Page<>(current, size);
        LambdaQueryWrapper<ScriptReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScriptReview::getScriptId, scriptId);
        
        if (!includeSpoiler) {
            wrapper.eq(ScriptReview::getHasSpoiler, YesNoEnum.NO);
        }
        
        wrapper.orderByDesc(ScriptReview::getCreatedAt);
        
        return this.page(page, wrapper);
    }

    @Override
    public ScriptReview getReviewById(Long id) {
        ScriptReview review = this.getById(id);
        if (review == null) {
            throw new BusinessException(404, "评价不存在");
        }
        return review;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScriptReview createReview(ReviewDTO reviewDTO, Long playerId) {
        Long scriptId = reviewDTO.getScriptId();
        
        if (!canCreateReview(playerId, scriptId)) {
            throw new BusinessException("您还没有玩过这个剧本，无法发表评价");
        }

        if (hasExistingReview(playerId, scriptId)) {
            throw new BusinessException("您已经对这个剧本发表过评价了");
        }

        ScriptReview review = new ScriptReview();
        BeanUtils.copyProperties(reviewDTO, review);
        review.setPlayerId(playerId);
        
        if (review.getHasSpoiler() == null) {
            review.setHasSpoiler(YesNoEnum.NO);
        }

        this.save(review);
        log.info("创建评价成功: id={}, scriptId={}, playerId={}", review.getId(), scriptId, playerId);
        
        return review;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScriptReview updateReview(Long id, ReviewDTO reviewDTO, Long playerId) {
        ScriptReview existingReview = getReviewById(id);
        
        if (!playerId.equals(existingReview.getPlayerId())) {
            throw new BusinessException(403, "无权修改他人的评价");
        }

        BeanUtils.copyProperties(reviewDTO, existingReview, "id", "scriptId", "playerId", "createdAt");
        this.updateById(existingReview);
        
        log.info("更新评价成功: id={}", id);
        return existingReview;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReview(Long id, Long playerId) {
        ScriptReview review = getReviewById(id);
        
        if (!playerId.equals(review.getPlayerId())) {
            throw new BusinessException(403, "无权删除他人的评价");
        }

        this.removeById(id);
        log.info("删除评价成功: id={}", id);
    }

    @Override
    public List<ScriptReview> getMyReviews(Long playerId) {
        return this.list(new LambdaQueryWrapper<ScriptReview>()
                .eq(ScriptReview::getPlayerId, playerId)
                .orderByDesc(ScriptReview::getCreatedAt));
    }

    @Override
    public boolean canCreateReview(Long playerId, Long scriptId) {
        return hasPlayerPlayedScript(playerId, scriptId);
    }

    @Override
    public boolean hasPlayerPlayedScript(Long playerId, Long scriptId) {
        List<PlayerBooking> bookings = playerBookingMapper.selectList(
                new LambdaQueryWrapper<PlayerBooking>()
                        .eq(PlayerBooking::getPlayerId, playerId)
                        .in(PlayerBooking::getStatus, BookingStatus.CHECKED_IN, BookingStatus.CONFIRMED)
        );

        if (bookings.isEmpty()) {
            return false;
        }

        List<Long> sessionIds = bookings.stream().map(PlayerBooking::getSessionId).toList();
        List<GameSession> sessions = gameSessionMapper.selectList(
                new LambdaQueryWrapper<GameSession>()
                        .in(GameSession::getId, sessionIds)
                        .eq(GameSession::getScriptId, scriptId)
                        .eq(GameSession::getStatus, SessionStatus.COMPLETED)
        );

        return !sessions.isEmpty();
    }

    private boolean hasExistingReview(Long playerId, Long scriptId) {
        return this.count(new LambdaQueryWrapper<ScriptReview>()
                .eq(ScriptReview::getPlayerId, playerId)
                .eq(ScriptReview::getScriptId, scriptId)) > 0;
    }
}
