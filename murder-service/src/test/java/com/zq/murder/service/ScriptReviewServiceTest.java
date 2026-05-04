package com.zq.murder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import com.zq.murder.service.impl.ScriptReviewServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScriptReviewServiceTest {

    @Mock
    private ScriptReviewMapper scriptReviewMapper;

    @Mock
    private PlayerBookingMapper playerBookingMapper;

    @Mock
    private GameSessionMapper gameSessionMapper;

    @InjectMocks
    private ScriptReviewServiceImpl scriptReviewService;

    private ScriptReview review;
    private ReviewDTO reviewDTO;
    private PlayerBooking booking;
    private GameSession session;

    @BeforeEach
    void setUp() {
        review = new ScriptReview();
        review.setId(1L);
        review.setScriptId(1L);
        review.setPlayerId(1L);
        review.setRating(5);
        review.setContent("很好玩的剧本！");
        review.setHasSpoiler(YesNoEnum.NO);

        reviewDTO = new ReviewDTO();
        reviewDTO.setScriptId(1L);
        reviewDTO.setRating(5);
        reviewDTO.setContent("很好玩的剧本！");
        reviewDTO.setHasSpoiler(YesNoEnum.NO);

        booking = new PlayerBooking();
        booking.setId(1L);
        booking.setPlayerId(1L);
        booking.setSessionId(1L);
        booking.setStatus(BookingStatus.CHECKED_IN);

        session = new GameSession();
        session.setId(1L);
        session.setScriptId(1L);
        session.setStatus(SessionStatus.COMPLETED);
    }

    @Test
    @DisplayName("测试游戏结束后可以评价")
    void testCanCreateReview_WhenGameCompleted_ShouldReturnTrue() {
        when(playerBookingMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(booking));
        when(gameSessionMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(session));

        boolean canReview = scriptReviewService.canCreateReview(1L, 1L);

        assertTrue(canReview);
    }

    @Test
    @DisplayName("测试游戏未完成时不能评价")
    void testCanCreateReview_WhenGameNotCompleted_ShouldReturnFalse() {
        session.setStatus(SessionStatus.IN_PROGRESS);

        when(playerBookingMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(booking));
        when(gameSessionMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(session));

        boolean canReview = scriptReviewService.canCreateReview(1L, 1L);

        assertFalse(canReview);
    }

    @Test
    @DisplayName("测试没有玩过剧本时不能评价")
    void testCanCreateReview_WhenNoBooking_ShouldReturnFalse() {
        when(playerBookingMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of());

        boolean canReview = scriptReviewService.canCreateReview(1L, 1L);

        assertFalse(canReview);
    }

    @Test
    @DisplayName("测试创建评价成功 - 无剧透")
    void testCreateReview_WhenCanReview_ShouldSuccess() {
        when(playerBookingMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(booking));
        when(gameSessionMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(session));
        when(scriptReviewMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(scriptReviewMapper.insert(any(ScriptReview.class))).thenReturn(1);

        ScriptReview created = scriptReviewService.createReview(reviewDTO, 1L);

        assertNotNull(created);
        verify(scriptReviewMapper, times(1)).insert(any(ScriptReview.class));
    }

    @Test
    @DisplayName("测试创建评价失败 - 没玩过剧本")
    void testCreateReview_WhenCannotReview_ShouldThrowException() {
        when(playerBookingMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of());

        assertThrows(BusinessException.class, () -> 
                scriptReviewService.createReview(reviewDTO, 1L));
    }

    @Test
    @DisplayName("测试创建评价失败 - 已评价过")
    void testCreateReview_WhenAlreadyReviewed_ShouldThrowException() {
        when(playerBookingMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(booking));
        when(gameSessionMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(session));
        when(scriptReviewMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        assertThrows(BusinessException.class, () -> 
                scriptReviewService.createReview(reviewDTO, 1L));
    }

    @Test
    @DisplayName("测试获取评价列表 - 含剧透标记的默认不显示")
    void testGetReviewsByScript_WhenIncludeSpoilerFalse_ShouldFilterSpoiler() {
        ScriptReview spoilerReview = new ScriptReview();
        spoilerReview.setId(2L);
        spoilerReview.setScriptId(1L);
        spoilerReview.setHasSpoiler(YesNoEnum.YES);

        when(scriptReviewMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(review));

        var result = scriptReviewService.getReviewsByScript(1L, 1, 10, false);

        assertEquals(0, result.getTotal());
        verify(scriptReviewMapper, times(1)).selectPage(any(), any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("测试获取评价列表 - 包含剧透内容")
    void testGetReviewsByScript_WhenIncludeSpoilerTrue_ShouldIncludeAll() {
        ScriptReview spoilerReview = new ScriptReview();
        spoilerReview.setId(2L);
        spoilerReview.setScriptId(1L);
        spoilerReview.setHasSpoiler(YesNoEnum.YES);

        when(scriptReviewMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(2L);

        var result = scriptReviewService.getReviewsByScript(1L, 1, 10, true);

        verify(scriptReviewMapper, times(1)).selectPage(any(), any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("测试删除评价 - 评价作者可以删除")
    void testDeleteReview_WhenOwner_ShouldSuccess() {
        review.setPlayerId(1L);
        when(scriptReviewMapper.selectById(1L)).thenReturn(review);
        when(scriptReviewMapper.deleteById(1L)).thenReturn(1);

        scriptReviewService.deleteReview(1L, 1L);

        verify(scriptReviewMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("测试删除评价 - 非评价作者不能删除")
    void testDeleteReview_WhenNotOwner_ShouldThrowException() {
        review.setPlayerId(2L);
        when(scriptReviewMapper.selectById(1L)).thenReturn(review);

        assertThrows(BusinessException.class, () -> 
                scriptReviewService.deleteReview(1L, 1L));
    }

    @Test
    @DisplayName("测试评价不存在时获取失败")
    void testGetReviewById_WhenNotExists_ShouldThrowException() {
        when(scriptReviewMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> scriptReviewService.getReviewById(999L));
    }
}
