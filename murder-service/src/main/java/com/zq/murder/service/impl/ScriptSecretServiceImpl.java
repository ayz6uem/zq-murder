package com.zq.murder.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zq.murder.common.enums.AccessLevel;
import com.zq.murder.common.enums.SecretType;
import com.zq.murder.common.enums.SessionStatus;
import com.zq.murder.common.exception.BusinessException;
import com.zq.murder.dao.mapper.GameSessionMapper;
import com.zq.murder.dao.mapper.ScriptSecretMapper;
import com.zq.murder.entity.GameSession;
import com.zq.murder.entity.ScriptSecret;
import com.zq.murder.service.ScriptSecretService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScriptSecretServiceImpl extends ServiceImpl<ScriptSecretMapper, ScriptSecret> implements ScriptSecretService {

    private final GameSessionMapper gameSessionMapper;

    private static final String ROLE_DM = "ROLE_DM";
    private static final String ROLE_ADMIN = "ROLE_ADMIN";
    private static final String ROLE_STORE_OWNER = "ROLE_STORE_OWNER";

    @Override
    public List<ScriptSecret> getSecretsByScript(Long scriptId) {
        return this.list(new LambdaQueryWrapper<ScriptSecret>()
                .eq(ScriptSecret::getScriptId, scriptId)
                .orderByAsc(ScriptSecret::getType));
    }

    @Override
    public ScriptSecret getSecretById(Long id) {
        ScriptSecret secret = this.getById(id);
        if (secret == null) {
            throw new BusinessException(404, "机密内容不存在");
        }
        return secret;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScriptSecret createSecret(ScriptSecret secret) {
        this.save(secret);
        log.info("创建剧本机密内容成功: id={}, scriptId={}, type={}", 
                secret.getId(), secret.getScriptId(), secret.getType());
        return secret;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScriptSecret updateSecret(Long id, ScriptSecret secret) {
        ScriptSecret existingSecret = getSecretById(id);
        secret.setId(id);
        this.updateById(secret);
        log.info("更新剧本机密内容成功: id={}", id);
        return secret;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSecret(Long id) {
        this.removeById(id);
        log.info("删除剧本机密内容成功: id={}", id);
    }

    @Override
    public ScriptSecret getSecretForAccess(Long sessionId, Long scriptId, SecretType type, Long userId, String userRole) {
        if (!canAccessSecret(sessionId, userId, userRole)) {
            throw new BusinessException(403, "无权访问该机密内容");
        }

        ScriptSecret secret = this.getOne(new LambdaQueryWrapper<ScriptSecret>()
                .eq(ScriptSecret::getScriptId, scriptId)
                .eq(ScriptSecret::getType, type));

        if (secret == null) {
            throw new BusinessException(404, "该类型的机密内容不存在");
        }

        if (AccessLevel.DMASTER.equals(secret.getAccessLevel())) {
            if (!isDMOrAdmin(userRole)) {
                throw new BusinessException(403, "该机密内容仅DM可访问");
            }
        }

        log.info("用户访问机密内容: sessionId={}, scriptId={}, type={}, userId={}", 
                sessionId, scriptId, type, userId);
        return secret;
    }

    @Override
    public boolean canAccessSecret(Long sessionId, Long userId, String userRole) {
        if (isDMOrAdmin(userRole)) {
            return true;
        }

        if (sessionId == null) {
            return false;
        }

        GameSession session = gameSessionMapper.selectById(sessionId);
        if (session == null) {
            return false;
        }

        if (!SessionStatus.IN_PROGRESS.equals(session.getStatus())) {
            return false;
        }

        return true;
    }

    private boolean isDMOrAdmin(String userRole) {
        if (userRole == null) {
            return false;
        }
        return ROLE_DM.equals(userRole) 
                || ROLE_ADMIN.equals(userRole) 
                || ROLE_STORE_OWNER.equals(userRole);
    }
}
