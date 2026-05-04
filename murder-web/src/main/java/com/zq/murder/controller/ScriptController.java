package com.zq.murder.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.murder.common.core.Result;
import com.zq.murder.entity.Script;
import com.zq.murder.entity.dto.ScriptDTO;
import com.zq.murder.entity.dto.ScriptQueryDTO;
import com.zq.murder.service.ScriptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "剧本管理", description = "剧本相关API")
@RestController
@RequestMapping("/api/scripts")
@RequiredArgsConstructor
public class ScriptController {

    private final ScriptService scriptService;

    @Operation(summary = "获取剧本列表（多条件筛选）")
    @GetMapping
    public Result<Page<Script>> getScripts(ScriptQueryDTO queryDTO) {
        Page<Script> scripts = scriptService.queryScripts(queryDTO);
        return Result.success(scripts);
    }

    @Operation(summary = "获取剧本详情（不含剧透）")
    @GetMapping("/{id}")
    public Result<Script> getScriptById(
            @Parameter(description = "剧本ID") @PathVariable Long id) {
        Script script = scriptService.getScriptById(id);
        return Result.success(script);
    }

    @Operation(summary = "录入剧本")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STORE_OWNER')")
    public Result<Script> createScript(@Valid @RequestBody ScriptDTO scriptDTO) {
        Script script = scriptService.createScript(scriptDTO);
        return Result.success(script);
    }

    @Operation(summary = "更新剧本")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STORE_OWNER')")
    public Result<Script> updateScript(
            @Parameter(description = "剧本ID") @PathVariable Long id,
            @Valid @RequestBody ScriptDTO scriptDTO) {
        Script script = scriptService.updateScript(id, scriptDTO);
        return Result.success(script);
    }

    @Operation(summary = "删除剧本（下架）")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STORE_OWNER')")
    public Result<Void> deleteScript(
            @Parameter(description = "剧本ID") @PathVariable Long id) {
        scriptService.deleteScript(id);
        return Result.success();
    }

    @Operation(summary = "检查剧本预警提示")
    @GetMapping("/{id}/warning")
    public Result<Boolean> checkScriptWarning(
            @Parameter(description = "剧本ID") @PathVariable Long id) {
        Script script = scriptService.getScriptById(id);
        boolean hasWarning = scriptService.checkWarningTrigger(script);
        return Result.success(hasWarning);
    }
}
