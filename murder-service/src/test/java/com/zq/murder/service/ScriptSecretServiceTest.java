package com.zq.murder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.murder.common.enums.AccessLevel;
import com.zq.murder.common.enums.SecretType;
import com.zq.murder.common.enums.SessionStatus;
import com.zq.murder.common.exception.BusinessException;
import com.zq.murder.dao.mapper.GameSessionMapper;
import com.zq.murder.dao.mapper.ScriptSecretMapper;
import com.zq.murder.entity.GameSession;
import com.zq.murder.entity.ScriptSecret;
import com.zq.murder.service.impl.ScriptSecretServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScriptSecretServiceTest {

    @Mock
    private ScriptSecretMapper scriptSecretMapper;

    @Mock
    private GameSessionMapper gameSessionMapper;

    @InjectMocks
    private ScriptSecretServiceImpl scriptSecretService;

    private ScriptSecret dmGuideSecret;
    private ScriptSecret playerSecret;
    private ScriptSecret restrictedSecret;
    private GameSession activeSession;
    private GameSession endedSession;

    private static final String ROLE_DM = "ROLE_DM";
    private static final String ROLE_PLAYER = "ROLE_PLAYER";
    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    @BeforeEach
    void setUp() {
        dmGuideSecret = new ScriptSecret();
        dmGuideSecret.setId(1L);
        dmGuideSecret.setScriptId(100L);
        dmGuideSecret.setType(SecretType.DMASTER_GUIDE);
        dmGuideSecret.setAccessLevel(AccessLevel.FULL_ACCESS);
        dmGuideSecret.setContent("DM指导内容");

        playerSecret = new ScriptSecret();
        playerSecret.setId(2L);
        playerSecret.setScriptId(100L);
        playerSecret.setType(SecretType.PLOT_REVEAL);
        playerSecret.setAccessLevel(AccessLevel.FULL_ACCESS);
        playerSecret.setContent("最终真相内容");

        restrictedSecret = new ScriptSecret();
        restrictedSecret.setId(3L);
        restrictedSecret.setScriptId(100L);
        restrictedSecret.setType(SecretType.DMASTER_GUIDE);
        restrictedSecret.setAccessLevel(AccessLevel.DMASTER);
        restrictedSecret.setContent("仅DM可查看的内容");

        activeSession = new GameSession();
        activeSession.setId(1L);
        activeSession.setScriptId(100L);
        activeSession.setStatus(SessionStatus.IN_PROGRESS);

        endedSession = new GameSession();
        endedSession.setId(2L);
        endedSession.setScriptId(100L);
        endedSession.setStatus(SessionStatus.COMPLETED);
    }

    @Test
    @DisplayName("测试DM在进行中的局访问普通机密成功")
    void testGetSecretForAccess_WhenDM_ShouldSuccess() {
        when(gameSessionMapper.selectById(1L)).thenReturn(activeSession);
        when(scriptSecretMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(dmGuideSecret);

        var result = scriptSecretService.getSecretForAccess(1L, 100L, SecretType.DMASTER_GUIDE, 1L, ROLE_DM);

        assertNotNull(result);
        assertEquals("DM指导内容", result.getContent());
    }

    @Test
    @DisplayName("测试玩家在进行中的局访问普通机密成功")
    void testGetSecretForAccess_WhenPlayerInProgress_ShouldSuccess() {
        when(gameSessionMapper.selectById(1L)).thenReturn(activeSession);
        when(scriptSecretMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(playerSecret);

        var result = scriptSecretService.getSecretForAccess(1L, 100L, SecretType.PLOT_REVEAL, 2L, ROLE_PLAYER);

        assertNotNull(result);
        assertEquals("最终真相内容", result.getContent());
    }

    @Test
    @DisplayName("测试玩家访问DM专属机密失败")
    void testGetSecretForAccess_WhenPlayerAccessDMOnly_ShouldThrowException() {
        when(gameSessionMapper.selectById(1L)).thenReturn(activeSession);
        when(scriptSecretMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(restrictedSecret);

        assertThrows(BusinessException.class, 
            () -> scriptSecretService.getSecretForAccess(1L, 100L, SecretType.DMASTER_GUIDE, 2L, ROLE_PLAYER));
    }

    @Test
    @DisplayName("测试DM访问DM专属机密成功")
    void testGetSecretForAccess_WhenDMAccessDMOnly_ShouldSuccess() {
        when(gameSessionMapper.selectById(1L)).thenReturn(activeSession);
        when(scriptSecretMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(restrictedSecret);

        var result = scriptSecretService.getSecretForAccess(1L, 100L, SecretType.DMASTER_GUIDE, 1L, ROLE_DM);

        assertNotNull(result);
        assertEquals("仅DM可查看的内容", result.getContent());
    }

    @Test
    @DisplayName("测试Admin访问DM专属机密成功")
    void testGetSecretForAccess_WhenAdminAccessDMOnly_ShouldSuccess() {
        when(gameSessionMapper.selectById(1L)).thenReturn(activeSession);
        when(scriptSecretMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(restrictedSecret);

        var result = scriptSecretService.getSecretForAccess(1L, 100L, SecretType.DMASTER_GUIDE, 3L, ROLE_ADMIN);

        assertNotNull(result);
        assertEquals("仅DM可查看的内容", result.getContent());
    }

    @Test
    @DisplayName("测试DM在已结束的局访问机密成功（DM不受会话状态限制）")
    void testGetSecretForAccess_WhenDMInEndedSession_ShouldSuccess() {
        when(scriptSecretMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(dmGuideSecret);

        var result = scriptSecretService.getSecretForAccess(2L, 100L, SecretType.DMASTER_GUIDE, 1L, ROLE_DM);

        assertNotNull(result);
        assertEquals("DM指导内容", result.getContent());
    }

    @Test
    @DisplayName("测试玩家在已结束的局访问机密失败")
    void testGetSecretForAccess_WhenPlayerInEndedSession_ShouldThrowException() {
        when(gameSessionMapper.selectById(2L)).thenReturn(endedSession);

        assertThrows(BusinessException.class, 
            () -> scriptSecretService.getSecretForAccess(2L, 100L, SecretType.PLOT_REVEAL, 2L, ROLE_PLAYER));
    }

    @Test
    @DisplayName("测试创建机密内容成功")
    void testCreateSecret_ShouldSuccess() {
        when(scriptSecretMapper.insert(any(ScriptSecret.class))).thenReturn(1);

        var created = scriptSecretService.createSecret(dmGuideSecret);

        assertNotNull(created);
        verify(scriptSecretMapper, times(1)).insert(any(ScriptSecret.class));
    }

    @Test
    @DisplayName("测试获取机密详情成功")
    void testGetSecretById_ShouldSuccess() {
        when(scriptSecretMapper.selectById(1L)).thenReturn(dmGuideSecret);

        var result = scriptSecretService.getSecretById(1L);

        assertNotNull(result);
        assertEquals(SecretType.DMASTER_GUIDE, result.getType());
    }

    @Test
    @DisplayName("测试获取不存在的机密失败")
    void testGetSecretById_WhenNotExists_ShouldThrowException() {
        when(scriptSecretMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> scriptSecretService.getSecretById(999L));
    }

    @Test
    @DisplayName("测试更新机密成功")
    void testUpdateSecret_ShouldSuccess() {
        ScriptSecret updatedSecret = new ScriptSecret();
        updatedSecret.setId(1L);
        updatedSecret.setScriptId(100L);
        updatedSecret.setType(SecretType.DMASTER_GUIDE);
        updatedSecret.setAccessLevel(AccessLevel.FULL_ACCESS);
        updatedSecret.setContent("更新后的DM指导内容");

        when(scriptSecretMapper.selectById(1L)).thenReturn(dmGuideSecret);
        when(scriptSecretMapper.updateById(any(ScriptSecret.class))).thenReturn(1);

        var result = scriptSecretService.updateSecret(1L, updatedSecret);

        assertNotNull(result);
        assertEquals("更新后的DM指导内容", result.getContent());
        verify(scriptSecretMapper, times(1)).updateById(any(ScriptSecret.class));
    }

    @Test
    @DisplayName("测试更新不存在的机密失败")
    void testUpdateSecret_WhenNotExists_ShouldThrowException() {
        when(scriptSecretMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, 
            () -> scriptSecretService.updateSecret(999L, new ScriptSecret()));
    }

    @Test
    @DisplayName("测试删除机密成功")
    void testDeleteSecret_ShouldSuccess() {
        when(scriptSecretMapper.deleteById(1L)).thenReturn(1);

        scriptSecretService.deleteSecret(1L);

        verify(scriptSecretMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("测试按剧本获取机密列表")
    void testGetSecretsByScript_ShouldSuccess() {
        when(scriptSecretMapper.selectList(any(LambdaQueryWrapper.class)))
            .thenReturn(List.of(dmGuideSecret, playerSecret));

        var result = scriptSecretService.getSecretsByScript(100L);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("测试玩家权限验证成功")
    void testCanAccessSecret_WhenPlayerInProgress_ShouldReturnTrue() {
        when(gameSessionMapper.selectById(1L)).thenReturn(activeSession);

        var result = scriptSecretService.canAccessSecret(1L, 2L, ROLE_PLAYER);

        assertTrue(result);
    }

    @Test
    @DisplayName("测试玩家在结束的局权限验证失败")
    void testCanAccessSecret_WhenPlayerInEndedSession_ShouldReturnFalse() {
        when(gameSessionMapper.selectById(2L)).thenReturn(endedSession);

        var result = scriptSecretService.canAccessSecret(2L, 2L, ROLE_PLAYER);

        assertFalse(result);
    }

    @Test
    @DisplayName("测试DM在结束的局权限验证成功")
    void testCanAccessSecret_WhenDMInEndedSession_ShouldReturnTrue() {
        var result = scriptSecretService.canAccessSecret(2L, 1L, ROLE_DM);

        assertTrue(result);
    }

    @Test
    @DisplayName("测试玩家在不存在的局权限验证失败")
    void testCanAccessSecret_WhenPlayerWithNullSession_ShouldReturnFalse() {
        var result = scriptSecretService.canAccessSecret(null, 2L, ROLE_PLAYER);

        assertFalse(result);
    }

    @Test
    @DisplayName("测试管理员权限验证成功")
    void testCanAccessSecret_WhenAdmin_ShouldReturnTrue() {
        var result = scriptSecretService.canAccessSecret(null, 3L, ROLE_ADMIN);

        assertTrue(result);
    }
}
