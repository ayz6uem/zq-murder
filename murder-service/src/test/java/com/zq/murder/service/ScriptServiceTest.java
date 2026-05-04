package com.zq.murder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.murder.common.enums.ScriptStatus;
import com.zq.murder.common.enums.ScriptType;
import com.zq.murder.common.enums.YesNoEnum;
import com.zq.murder.common.exception.BusinessException;
import com.zq.murder.dao.mapper.ScriptMapper;
import com.zq.murder.entity.Script;
import com.zq.murder.entity.dto.ScriptDTO;
import com.zq.murder.entity.dto.ScriptQueryDTO;
import com.zq.murder.service.impl.ScriptServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScriptServiceTest {

    @Mock
    private ScriptMapper scriptMapper;

    @InjectMocks
    private ScriptServiceImpl scriptService;

    private Script normalScript;
    private Script highTearScript;
    private Script highHorrorScript;
    private Script highBothScript;
    private ScriptDTO scriptDTO;

    @BeforeEach
    void setUp() {
        normalScript = new Script();
        normalScript.setId(1L);
        normalScript.setName("普通剧本");
        normalScript.setType(ScriptType.MURDER_MYSTERY);
        normalScript.setPlayerCountMin(5);
        normalScript.setPlayerCountMax(8);
        normalScript.setTearIndex(2);
        normalScript.setHorrorIndex(1);
        normalScript.setStatus(ScriptStatus.AVAILABLE);

        highTearScript = new Script();
        highTearScript.setId(2L);
        highTearScript.setName("催泪剧本");
        highTearScript.setType(ScriptType.EMOTIONAL);
        highTearScript.setTearIndex(4);
        highTearScript.setHorrorIndex(1);
        highTearScript.setStatus(ScriptStatus.AVAILABLE);

        highHorrorScript = new Script();
        highHorrorScript.setId(3L);
        highHorrorScript.setName("恐怖剧本");
        highHorrorScript.setType(ScriptType.HORROR);
        highHorrorScript.setTearIndex(1);
        highHorrorScript.setHorrorIndex(5);
        highHorrorScript.setStatus(ScriptStatus.AVAILABLE);

        highBothScript = new Script();
        highBothScript.setId(4L);
        highBothScript.setName("恐怖催泪剧本");
        highBothScript.setType(ScriptType.SUSPENSE);
        highBothScript.setTearIndex(5);
        highBothScript.setHorrorIndex(4);
        highBothScript.setStatus(ScriptStatus.AVAILABLE);

        scriptDTO = new ScriptDTO();
        scriptDTO.setName("测试剧本");
        scriptDTO.setType(ScriptType.MURDER_MYSTERY);
        scriptDTO.setTheme("推理");
        scriptDTO.setPlayerCountMin(5);
        scriptDTO.setPlayerCountMax(8);
        scriptDTO.setDmRequired(YesNoEnum.YES);
        scriptDTO.setHasNpc(YesNoEnum.NO);
        scriptDTO.setTearIndex(2);
        scriptDTO.setHorrorIndex(1);
        scriptDTO.setPrice(BigDecimal.valueOf(100));
    }

    @Test
    @DisplayName("测试普通剧本无预警提示")
    void testCheckWarningTrigger_WhenNormal_ShouldReturnFalse() {
        boolean result = scriptService.checkWarningTrigger(normalScript);
        assertFalse(result);
    }

    @Test
    @DisplayName("测试催泪指数≥4的剧本触发预警")
    void testCheckWarningTrigger_WhenHighTear_ShouldReturnTrue() {
        boolean result = scriptService.checkWarningTrigger(highTearScript);
        assertTrue(result);
    }

    @Test
    @DisplayName("测试恐怖指数≥4的剧本触发预警")
    void testCheckWarningTrigger_WhenHighHorror_ShouldReturnTrue() {
        boolean result = scriptService.checkWarningTrigger(highHorrorScript);
        assertTrue(result);
    }

    @Test
    @DisplayName("测试催泪和恐怖指数都≥4时返回true")
    void testCheckWarningTrigger_WhenHighBoth_ShouldReturnTrue() {
        boolean result = scriptService.checkWarningTrigger(highBothScript);
        assertTrue(result);
    }

    @Test
    @DisplayName("测试null剧本返回false")
    void testCheckWarningTrigger_WhenNull_ShouldReturnFalse() {
        boolean result = scriptService.checkWarningTrigger(null);
        assertFalse(result);
    }

    @Test
    @DisplayName("测试创建剧本成功")
    void testCreateScript_ShouldSuccess() {
        when(scriptMapper.insert(any(Script.class))).thenReturn(1);

        Script created = scriptService.createScript(scriptDTO);

        assertNotNull(created);
        assertEquals("测试剧本", created.getName());
        verify(scriptMapper, times(1)).insert(any(Script.class));
    }

    @Test
    @DisplayName("测试获取剧本详情成功")
    void testGetScriptById_ShouldSuccess() {
        when(scriptMapper.selectById(1L)).thenReturn(normalScript);

        Script result = scriptService.getScriptById(1L);

        assertNotNull(result);
        assertEquals("普通剧本", result.getName());
    }

    @Test
    @DisplayName("测试获取不存在的剧本失败")
    void testGetScriptById_WhenNotExists_ShouldThrowException() {
        when(scriptMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> scriptService.getScriptById(999L));
    }

    @Test
    @DisplayName("测试获取已下架的剧本失败")
    void testGetScriptById_WhenRetired_ShouldThrowException() {
        normalScript.setStatus(ScriptStatus.RETIRED);
        when(scriptMapper.selectById(1L)).thenReturn(normalScript);

        assertThrows(BusinessException.class, () -> scriptService.getScriptById(1L));
    }

    @Test
    @DisplayName("测试删除剧本成功")
    void testDeleteScript_ShouldSuccess() {
        when(scriptMapper.selectById(1L)).thenReturn(normalScript);
        when(scriptMapper.updateById(any(Script.class))).thenReturn(1);

        scriptService.deleteScript(1L);

        verify(scriptMapper, times(1)).updateById(any(Script.class));
        assertEquals(ScriptStatus.RETIRED, normalScript.getStatus());
    }

    @Test
    @DisplayName("测试删除不存在的剧本失败")
    void testDeleteScript_WhenNotExists_ShouldThrowException() {
        when(scriptMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> scriptService.deleteScript(999L));
    }

    @Test
    @DisplayName("测试按类型查询剧本")
    void testQueryScripts_ByType_ShouldFilter() {
        ScriptQueryDTO queryDTO = new ScriptQueryDTO();
        queryDTO.setType(ScriptType.HORROR);
        queryDTO.setCurrent(1L);
        queryDTO.setSize(10L);

        Page<Script> page = new Page<>(1, 10);
        page.setRecords(List.of(highHorrorScript));
        page.setTotal(1);

        when(scriptMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        var result = scriptService.queryScripts(queryDTO);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
    }

    @Test
    @DisplayName("测试按人数查询剧本")
    void testQueryScripts_ByPlayerCount_ShouldFilter() {
        ScriptQueryDTO queryDTO = new ScriptQueryDTO();
        queryDTO.setPlayerCount(5);
        queryDTO.setCurrent(1L);
        queryDTO.setSize(10L);

        Page<Script> page = new Page<>(1, 10);
        page.setRecords(List.of(normalScript));
        page.setTotal(1);

        when(scriptMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        var result = scriptService.queryScripts(queryDTO);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
    }

    @Test
    @DisplayName("测试按催泪指数筛选")
    void testQueryScripts_ByMinTearIndex_ShouldFilter() {
        ScriptQueryDTO queryDTO = new ScriptQueryDTO();
        queryDTO.setMinTearIndex(4);
        queryDTO.setCurrent(1L);
        queryDTO.setSize(10L);

        Page<Script> page = new Page<>(1, 10);
        page.setRecords(List.of(highTearScript, highBothScript));
        page.setTotal(2);

        when(scriptMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        var result = scriptService.queryScripts(queryDTO);

        assertNotNull(result);
        assertEquals(2, result.getTotal());
    }

    @Test
    @DisplayName("测试按关键词搜索")
    void testQueryScripts_ByKeyword_ShouldFilter() {
        ScriptQueryDTO queryDTO = new ScriptQueryDTO();
        queryDTO.setKeyword("恐怖");
        queryDTO.setCurrent(1L);
        queryDTO.setSize(10L);

        Page<Script> page = new Page<>(1, 10);
        page.setRecords(List.of(highHorrorScript, highBothScript));
        page.setTotal(2);

        when(scriptMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        var result = scriptService.queryScripts(queryDTO);

        assertNotNull(result);
        assertEquals(2, result.getTotal());
    }

    @Test
    @DisplayName("测试创建剧本时人数验证失败")
    void testCreateScript_WhenMinGreaterThanMax_ShouldThrowException() {
        scriptDTO.setPlayerCountMin(10);
        scriptDTO.setPlayerCountMax(5);

        assertThrows(BusinessException.class, () -> scriptService.createScript(scriptDTO));
    }

    @Test
    @DisplayName("测试获取门店剧本列表")
    void testGetScriptsByStore_ShouldSuccess() {
        when(scriptMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(normalScript, highTearScript));

        var result = scriptService.getScriptsByStore(1L);

        assertNotNull(result);
        assertEquals(2, result.size());
    }
}
