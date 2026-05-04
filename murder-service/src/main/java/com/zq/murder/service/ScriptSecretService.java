package com.zq.murder.service;

import com.zq.murder.entity.ScriptSecret;
import com.zq.murder.common.enums.SecretType;

import java.util.List;

public interface ScriptSecretService {

    List<ScriptSecret> getSecretsByScript(Long scriptId);

    ScriptSecret getSecretById(Long id);

    ScriptSecret createSecret(ScriptSecret secret);

    ScriptSecret updateSecret(Long id, ScriptSecret secret);

    void deleteSecret(Long id);

    ScriptSecret getSecretForAccess(Long sessionId, Long scriptId, SecretType type, Long userId, String userRole);

    boolean canAccessSecret(Long sessionId, Long userId, String userRole);
}
