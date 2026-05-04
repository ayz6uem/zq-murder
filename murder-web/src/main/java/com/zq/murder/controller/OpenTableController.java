package com.zq.murder.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.murder.common.core.Result;
import com.zq.murder.entity.OpenTable;
import com.zq.murder.entity.dto.OpenTableDTO;
import com.zq.murder.service.OpenTableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "拼场管理", description = "拼场相关API")
@RestController
@RequestMapping("/api/open-tables")
@RequiredArgsConstructor
public class OpenTableController {

    private final OpenTableService openTableService;

    @Operation(summary = "获取拼场列表")
    @GetMapping
    public Result<Page<OpenTable>> getOpenTables(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "门店ID") @RequestParam(required = false) Long storeId,
            @Parameter(description = "剧本ID") @RequestParam(required = false) Long scriptId) {
        Page<OpenTable> tables = openTableService.getOpenTables(current, size, storeId, scriptId);
        return Result.success(tables);
    }

    @Operation(summary = "获取拼场详情")
    @GetMapping("/{id}")
    public Result<OpenTable> getOpenTableById(
            @Parameter(description = "拼场ID") @PathVariable Long id) {
        OpenTable openTable = openTableService.getOpenTableById(id);
        return Result.success(openTable);
    }

    @Operation(summary = "发起拼场")
    @PostMapping
    public Result<OpenTable> createOpenTable(
            @Valid @RequestBody OpenTableDTO openTableDTO,
            @AuthenticationPrincipal Long creatorId) {
        OpenTable openTable = openTableService.createOpenTable(openTableDTO, creatorId);
        return Result.success(openTable);
    }

    @Operation(summary = "加入拼场")
    @PostMapping("/{id}/join")
    public Result<Void> joinOpenTable(
            @Parameter(description = "拼场ID") @PathVariable Long id,
            @RequestParam(required = false) String playerName,
            @RequestParam(required = false) String playerPhone,
            @RequestParam(required = false) String character,
            @AuthenticationPrincipal Long playerId) {
        openTableService.joinOpenTable(id, playerId, playerName, playerPhone, character);
        return Result.success();
    }

    @Operation(summary = "取消拼场")
    @PostMapping("/{id}/cancel")
    public Result<Void> cancelOpenTable(
            @Parameter(description = "拼场ID") @PathVariable Long id,
            @AuthenticationPrincipal Long operatorId) {
        openTableService.cancelOpenTable(id, operatorId);
        return Result.success();
    }

    @Operation(summary = "关闭拼场招募")
    @PostMapping("/{id}/close")
    public Result<Void> closeOpenTable(
            @Parameter(description = "拼场ID") @PathVariable Long id) {
        openTableService.closeOpenTable(id);
        return Result.success();
    }
}
