package com.zq.murder.entity.dto;

import com.zq.murder.common.enums.Difficulty;
import com.zq.murder.common.enums.ScriptType;
import com.zq.murder.common.enums.YesNoEnum;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class ScriptQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String keyword;

    private ScriptType type;

    private Integer playerCount;

    private BigDecimal minDuration;

    private BigDecimal maxDuration;

    private Difficulty difficulty;

    private YesNoEnum dmRequired;

    private String tag;

    private Integer minTearIndex;

    private Integer minHorrorIndex;

    private Integer minReasoningIndex;

    private Integer minImmersionIndex;

    private Long current = 1L;

    private Long size = 10L;

    private String sortField = "createdAt";

    private String sortOrder = "DESC";
}
