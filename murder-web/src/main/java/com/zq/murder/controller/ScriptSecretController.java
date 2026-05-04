package com.zq.murder.controller;

import com.zq.murder.common.core.Result;
import com.zq.murder.common.enums.SecretType;
import com.zq.murder.entity.ScriptSecret;
import com.zq.murder.service.ScriptSecretService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "剧本机密内容", description = "剧本机密内容相关API（剧情真相、线索卡、DM手册等）")
@RestController
@RequestMapping("/api/scripts")
@RequiredArgsConstructor
public class ScriptSecretController {

    private final ScriptSecretService scriptSecretService;

    @Operation(summary = "获取剧本所有机密内容（管理端）")
    @GetMapping("/{scriptId}/secrets")
    @PreAuthorize("hasAnyRole('ADMIN', 'STORE_OWNER', 'DM')")
    public Result<List<ScriptSecret>> getSecretsByScript(
            @Parameter(description = "剧本ID") @PathVariable Long scriptId) {
        List<ScriptSecret> secrets = scriptSecretService.getSecretsByScript(scriptId);
        return Result.success(secrets);
    }

    @Operation(summary = "录入剧本机密内容")
    @PostMapping("/{scriptId}/secrets")
    @PreAuthorize("hasAnyRole('ADMIN', 'STORE_OWNER')")
    public Result<ScriptSecret> createSecret(
            @Parameter(description = "剧本ID") @PathVariable Long scriptId,
            @RequestBody ScriptSecret secret) {
        secret.setScriptId(scriptId);
        ScriptSecret created = scriptSecretService.createSecret(secret);
        return Result.success(created);
    }

    @Operation(summary = "获取机密内容（DM视角/游戏进行中）")
    @GetMapping("/sessions/{sessionId}/secrets/{type}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STORE_OWNER', 'DM', 'PLAYER')")
    public Result<ScriptSecret> getSecretForAccess(
            @Parameter(description = "场次ID") @PathVariable Long sessionId,
            @Parameter(description = "机密类型: PLOT_REVEAL/CLUE_CARD/DMASTER_GUIDE/EVIDENCE_CARD/CHARACTER_SECRET") 
            @PathVariable SecretType type,
            @Parameter(description = "剧本ID") @RequestParam Long scriptId,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        String userRole = authentication.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse("ROLE_PLAYER");
        
        ScriptSecret secret = scriptSecretService.getSecretForAccess(sessionId, scriptId, type, userId, userRole);
        return Result.success(secret);
    }

    @Operation(summary = "更新机密内容")
    @PutMapping("/secrets/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STORE_OWNER')")
    public Result<ScriptSecret> updateSecret(
            @Parameter(description = "机密内容ID") @PathVariable Long id,
            @RequestBody ScriptSecret secret) {
        ScriptSecret updated = scriptSecretService.updateSecret(id, secret);
        return Result.success(updated);
    }

    @Operation(summary = "删除机密内容")
    @DeleteMapping("/secrets/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STORE_OWNER')")
    public Result<Void> deleteSecret(
            @Parameter(description = "机密内容ID") @PathVariable Long id) {
        scriptSecretService.deleteSecret(id);
        return Result.success();
    }
}
