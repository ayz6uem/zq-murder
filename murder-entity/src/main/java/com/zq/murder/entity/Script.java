package com.zq.murder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zq.murder.common.enums.Difficulty;
import com.zq.murder.common.enums.ScriptStatus;
import com.zq.murder.common.enums.ScriptType;
import com.zq.murder.common.enums.YesNoEnum;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_script")
public class Script implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    @TableField("type")
    private ScriptType type;

    private String theme;

    private Integer playerCountMin;

    private Integer playerCountMax;

    private BigDecimal duration;

    private Difficulty difficulty;

    private YesNoEnum dmRequired;

    private YesNoEnum hasNpc;

    private String plotSummary;

    private String highlights;

    private Integer tearIndex;

    private Integer horrorIndex;

    private Integer reasoningIndex;

    private Integer immersionIndex;

    private String roleDescriptions;

    private String publisher;

    private BigDecimal price;

    private ScriptStatus status;

    private String images;

    private String tags;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
