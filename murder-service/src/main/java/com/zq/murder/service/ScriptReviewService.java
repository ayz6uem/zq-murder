package com.zq.murder.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.murder.entity.ScriptReview;
import com.zq.murder.entity.dto.ReviewDTO;

import java.util.List;

public interface ScriptReviewService {

    Page<ScriptReview> getReviewsByScript(Long scriptId, int current, int size, boolean includeSpoiler);

    ScriptReview getReviewById(Long id);

    ScriptReview createReview(ReviewDTO reviewDTO, Long playerId);

    ScriptReview updateReview(Long id, ReviewDTO reviewDTO, Long playerId);

    void deleteReview(Long id, Long playerId);

    List<ScriptReview> getMyReviews(Long playerId);

    boolean canCreateReview(Long playerId, Long scriptId);

    boolean hasPlayerPlayedScript(Long playerId, Long scriptId);
}
