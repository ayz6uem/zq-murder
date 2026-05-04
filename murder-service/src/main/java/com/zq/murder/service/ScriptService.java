package com.zq.murder.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.murder.entity.Script;
import com.zq.murder.entity.dto.ScriptDTO;
import com.zq.murder.entity.dto.ScriptQueryDTO;

import java.util.List;

public interface ScriptService {

    Page<Script> queryScripts(ScriptQueryDTO queryDTO);

    Script getScriptById(Long id);

    Script createScript(ScriptDTO scriptDTO);

    Script updateScript(Long id, ScriptDTO scriptDTO);

    void deleteScript(Long id);

    List<Script> getScriptsByStore(Long storeId);

    boolean checkWarningTrigger(Script script);
}
