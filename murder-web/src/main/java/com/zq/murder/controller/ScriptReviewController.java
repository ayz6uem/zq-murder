package com.zq.murder.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.murder.common.core.Result;
import com.zq.murder.entity.ScriptReview;
import com.zq.murder.entity.dto.ReviewDTO;
import com.zq.murder.service.ScriptReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "剧本评价", description = "剧本评价相关API")
@RestController
@RequestMapping("/api/scripts")
@RequiredArgsConstructor
public class ScriptReviewController {

    private final ScriptReviewService scriptReviewService;

    @Operation(summary = "获取剧本评价列表")
    @GetMapping("/{scriptId}/reviews")
    public Result<Page<ScriptReview>> getReviewsByScript(
            @Parameter(description = "剧本ID") @PathVariable Long scriptId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "是否包含剧透内容") @RequestParam(defaultValue = "false") boolean includeSpoiler) {
        Page<ScriptReview> reviews = scriptReviewService.getReviewsByScript(scriptId, current, size, includeSpoiler);
        return Result.success(reviews);
    }

    @Operation(summary = "发表评价")
    @PostMapping("/{scriptId}/reviews")
    public Result<ScriptReview> createReview(
            @Parameter(description = "剧本ID") @PathVariable Long scriptId,
            @Valid @RequestBody ReviewDTO reviewDTO,
            @AuthenticationPrincipal Long playerId) {
        reviewDTO.setScriptId(scriptId);
        ScriptReview review = scriptReviewService.createReview(reviewDTO, playerId);
        return Result.success(review);
    }

    @Operation(summary = "更新评价")
    @PutMapping("/reviews/{id}")
    public Result<ScriptReview> updateReview(
            @Parameter(description = "评价ID") @PathVariable Long id,
            @Valid @RequestBody ReviewDTO reviewDTO,
            @AuthenticationPrincipal Long playerId) {
        ScriptReview review = scriptReviewService.updateReview(id, reviewDTO, playerId);
        return Result.success(review);
    }

    @Operation(summary = "删除评价")
    @DeleteMapping("/reviews/{id}")
    public Result<Void> deleteReview(
            @Parameter(description = "评价ID") @PathVariable Long id,
            @AuthenticationPrincipal Long playerId) {
        scriptReviewService.deleteReview(id, playerId);
        return Result.success();
    }

    @Operation(summary = "检查是否可以评价")
    @GetMapping("/{scriptId}/can-review")
    public Result<Boolean> canCreateReview(
            @Parameter(description = "剧本ID") @PathVariable Long scriptId,
            @AuthenticationPrincipal Long playerId) {
        boolean canReview = scriptReviewService.canCreateReview(playerId, scriptId);
        return Result.success(canReview);
    }
}
