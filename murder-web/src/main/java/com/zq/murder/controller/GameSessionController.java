package com.zq.murder.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.murder.common.core.Result;
import com.zq.murder.entity.GameSession;
import com.zq.murder.entity.dto.SessionDTO;
import com.zq.murder.service.GameSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "场次管理", description = "场次相关API")
@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class GameSessionController {

    private final GameSessionService gameSessionService;

    @Operation(summary = "获取场次列表")
    @GetMapping
    public Result<Page<GameSession>> getSessions(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "门店ID") @RequestParam(required = false) Long storeId,
            @Parameter(description = "房间ID") @RequestParam(required = false) Long roomId,
            @Parameter(description = "日期") @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        Page<GameSession> sessions = gameSessionService.getSessions(current, size, storeId, roomId, date);
        return Result.success(sessions);
    }

    @Operation(summary = "获取场次详情")
    @GetMapping("/{id}")
    public Result<GameSession> getSessionById(
            @Parameter(description = "场次ID") @PathVariable Long id) {
        GameSession session = gameSessionService.getSessionById(id);
        return Result.success(session);
    }

    @Operation(summary = "创建预约场次")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STORE_OWNER', 'DM')")
    public Result<GameSession> createSession(@Valid @RequestBody SessionDTO sessionDTO) {
        GameSession session = gameSessionService.createSession(sessionDTO);
        return Result.success(session);
    }

    @Operation(summary = "更新场次")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STORE_OWNER', 'DM')")
    public Result<GameSession> updateSession(
            @Parameter(description = "场次ID") @PathVariable Long id,
            @Valid @RequestBody SessionDTO sessionDTO) {
        GameSession session = gameSessionService.updateSession(id, sessionDTO);
        return Result.success(session);
    }

    @Operation(summary = "开始游戏")
    @PutMapping("/{id}/start")
    @PreAuthorize("hasAnyRole('ADMIN', 'STORE_OWNER', 'DM')")
    public Result<Void> startSession(
            @Parameter(description = "场次ID") @PathVariable Long id,
            @Parameter(description = "DM ID") @RequestParam(required = false) Long dmId) {
        gameSessionService.startSession(id, dmId);
        return Result.success();
    }

    @Operation(summary = "结束游戏")
    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'STORE_OWNER', 'DM')")
    public Result<Void> completeSession(
            @Parameter(description = "场次ID") @PathVariable Long id) {
        gameSessionService.completeSession(id);
        return Result.success();
    }

    @Operation(summary = "取消场次")
    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'STORE_OWNER', 'DM')")
    public Result<Void> cancelSession(
            @Parameter(description = "场次ID") @PathVariable Long id) {
        gameSessionService.cancelSession(id);
        return Result.success();
    }

    @Operation(summary = "获取DM今日场次列表")
    @GetMapping("/dm/today")
    @PreAuthorize("hasAnyRole('DM')")
    public Result<List<GameSession>> getTodaySessionsByDM(
            @Parameter(description = "DM ID") @RequestParam Long dmId) {
        List<GameSession> sessions = gameSessionService.getTodaySessionsByDM(dmId);
        return Result.success(sessions);
    }

    @Operation(summary = "检查房间时间冲突")
    @GetMapping("/check-room-conflict")
    @PreAuthorize("hasAnyRole('ADMIN', 'STORE_OWNER', 'DM')")
    public Result<Boolean> checkRoomConflict(
            @Parameter(description = "房间ID") @RequestParam Long roomId,
            @Parameter(description = "日期") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @Parameter(description = "开始时间") @RequestParam @DateTimeFormat(pattern = "HH:mm") java.time.LocalTime startTime,
            @Parameter(description = "结束时间") @RequestParam @DateTimeFormat(pattern = "HH:mm") java.time.LocalTime endTime,
            @Parameter(description = "排除的场次ID") @RequestParam(required = false) Long excludeSessionId) {
        boolean conflict = gameSessionService.checkRoomConflict(roomId, date, startTime, endTime, excludeSessionId);
        return Result.success(conflict);
    }

    @Operation(summary = "检查DM排班冲突")
    @GetMapping("/check-dm-conflict")
    @PreAuthorize("hasAnyRole('ADMIN', 'STORE_OWNER', 'DM')")
    public Result<Boolean> checkDMConflict(
            @Parameter(description = "DM ID") @RequestParam Long dmId,
            @Parameter(description = "日期") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @Parameter(description = "开始时间") @RequestParam @DateTimeFormat(pattern = "HH:mm") java.time.LocalTime startTime,
            @Parameter(description = "结束时间") @RequestParam @DateTimeFormat(pattern = "HH:mm") java.time.LocalTime endTime,
            @Parameter(description = "排除的场次ID") @RequestParam(required = false) Long excludeSessionId) {
        boolean conflict = gameSessionService.checkDMConflict(dmId, date, startTime, endTime, excludeSessionId);
        return Result.success(conflict);
    }
}
