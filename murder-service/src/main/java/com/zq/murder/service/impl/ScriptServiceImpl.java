package com.zq.murder.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zq.murder.common.enums.Difficulty;
import com.zq.murder.common.enums.ScriptStatus;
import com.zq.murder.common.enums.ScriptType;
import com.zq.murder.common.enums.YesNoEnum;
import com.zq.murder.common.exception.BusinessException;
import com.zq.murder.dao.mapper.ScriptMapper;
import com.zq.murder.entity.Script;
import com.zq.murder.entity.dto.ScriptDTO;
import com.zq.murder.entity.dto.ScriptQueryDTO;
import com.zq.murder.service.ScriptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScriptServiceImpl extends ServiceImpl<ScriptMapper, Script> implements ScriptService {

    private static final int WARNING_INDEX_THRESHOLD = 4;

    @Override
    public Page<Script> queryScripts(ScriptQueryDTO queryDTO) {
        Page<Script> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        LambdaQueryWrapper<Script> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(queryDTO.getKeyword())) {
            wrapper.like(Script::getName, queryDTO.getKeyword())
                    .or().like(Script::getTheme, queryDTO.getKeyword());
        }

        if (queryDTO.getType() != null) {
            wrapper.eq(Script::getType, queryDTO.getType());
        }

        if (queryDTO.getPlayerCount() != null) {
            wrapper.le(Script::getPlayerCountMin, queryDTO.getPlayerCount())
                    .ge(Script::getPlayerCountMax, queryDTO.getPlayerCount());
        }

        if (queryDTO.getMinDuration() != null) {
            wrapper.ge(Script::getDuration, queryDTO.getMinDuration());
        }
        if (queryDTO.getMaxDuration() != null) {
            wrapper.le(Script::getDuration, queryDTO.getMaxDuration());
        }

        if (queryDTO.getDifficulty() != null) {
            wrapper.eq(Script::getDifficulty, queryDTO.getDifficulty());
        }

        if (queryDTO.getDmRequired() != null) {
            wrapper.eq(Script::getDmRequired, queryDTO.getDmRequired());
        }

        if (StringUtils.hasText(queryDTO.getTag())) {
            wrapper.like(Script::getTags, queryDTO.getTag());
        }

        if (queryDTO.getMinTearIndex() != null) {
            wrapper.ge(Script::getTearIndex, queryDTO.getMinTearIndex());
        }
        if (queryDTO.getMinHorrorIndex() != null) {
            wrapper.ge(Script::getHorrorIndex, queryDTO.getMinHorrorIndex());
        }
        if (queryDTO.getMinReasoningIndex() != null) {
            wrapper.ge(Script::getReasoningIndex, queryDTO.getMinReasoningIndex());
        }
        if (queryDTO.getMinImmersionIndex() != null) {
            wrapper.ge(Script::getImmersionIndex, queryDTO.getMinImmersionIndex());
        }

        wrapper.eq(Script::getStatus, ScriptStatus.AVAILABLE);

        boolean isDesc = "DESC".equalsIgnoreCase(queryDTO.getSortOrder());
        applySortOrder(wrapper, queryDTO.getSortField(), isDesc);

        return this.page(page, wrapper);
    }

    private void applySortOrder(LambdaQueryWrapper<Script> wrapper, String sortField, boolean isDesc) {
        if (isDesc) {
            switch (sortField != null ? sortField : "") {
                case "name":
                    wrapper.orderByDesc(Script::getName);
                    break;
                case "duration":
                    wrapper.orderByDesc(Script::getDuration);
                    break;
                case "price":
                    wrapper.orderByDesc(Script::getPrice);
                    break;
                case "difficulty":
                    wrapper.orderByDesc(Script::getDifficulty);
                    break;
                case "createdAt":
                default:
                    wrapper.orderByDesc(Script::getCreatedAt);
                    break;
            }
        } else {
            switch (sortField != null ? sortField : "") {
                case "name":
                    wrapper.orderByAsc(Script::getName);
                    break;
                case "duration":
                    wrapper.orderByAsc(Script::getDuration);
                    break;
                case "price":
                    wrapper.orderByAsc(Script::getPrice);
                    break;
                case "difficulty":
                    wrapper.orderByAsc(Script::getDifficulty);
                    break;
                case "createdAt":
                default:
                    wrapper.orderByAsc(Script::getCreatedAt);
                    break;
            }
        }
    }

    @Override
    @Cacheable(value = "scripts", key = "#id")
    public Script getScriptById(Long id) {
        Script script = this.getById(id);
        if (script == null || ScriptStatus.RETIRED.equals(script.getStatus())) {
            throw new BusinessException(404, "剧本不存在或已下架");
        }
        return script;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Script createScript(ScriptDTO scriptDTO) {
        validateScriptDTO(scriptDTO);
        Script script = new Script();
        BeanUtils.copyProperties(scriptDTO, script);
        script.setStatus(ScriptStatus.AVAILABLE);
        this.save(script);
        log.info("创建剧本成功: id={}, name={}", script.getId(), script.getName());
        return script;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "scripts", key = "#id")
    public Script updateScript(Long id, ScriptDTO scriptDTO) {
        Script existingScript = this.getById(id);
        if (existingScript == null) {
            throw new BusinessException(404, "剧本不存在");
        }
        validateScriptDTO(scriptDTO);
        BeanUtils.copyProperties(scriptDTO, existingScript, "id", "createdAt");
        this.updateById(existingScript);
        log.info("更新剧本成功: id={}", id);
        return existingScript;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "scripts", key = "#id")
    public void deleteScript(Long id) {
        Script script = this.getById(id);
        if (script == null) {
            throw new BusinessException(404, "剧本不存在");
        }
        script.setStatus(ScriptStatus.RETIRED);
        this.updateById(script);
        log.info("下架剧本成功: id={}", id);
    }

    @Override
    public List<Script> getScriptsByStore(Long storeId) {
        return this.list(new LambdaQueryWrapper<Script>()
                .eq(Script::getStatus, ScriptStatus.AVAILABLE)
                .orderByDesc(Script::getCreatedAt));
    }

    @Override
    public boolean checkWarningTrigger(Script script) {
        if (script == null) {
            return false;
        }
        boolean tearWarning = script.getTearIndex() != null && script.getTearIndex() >= WARNING_INDEX_THRESHOLD;
        boolean horrorWarning = script.getHorrorIndex() != null && script.getHorrorIndex() >= WARNING_INDEX_THRESHOLD;
        return tearWarning || horrorWarning;
    }

    private void validateScriptDTO(ScriptDTO scriptDTO) {
        if (scriptDTO.getPlayerCountMin() > scriptDTO.getPlayerCountMax()) {
            throw new BusinessException("最少人数不能大于最多人数");
        }
    }
}
