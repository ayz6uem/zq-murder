package com.zq.murder.entity.dto;

import com.zq.murder.common.enums.Difficulty;
import com.zq.murder.common.enums.ScriptStatus;
import com.zq.murder.common.enums.ScriptType;
import com.zq.murder.common.enums.YesNoEnum;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class ScriptDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotBlank(message = "剧本名称不能为空")
    @Size(max = 100, message = "剧本名称不能超过100个字符")
    private String name;

    @NotNull(message = "剧本类型不能为空")
    private ScriptType type;

    @Size(max = 50, message = "题材不能超过50个字符")
    private String theme;

    @NotNull(message = "最少人数不能为空")
    @Min(value = 1, message = "最少人数必须大于等于1")
    @Max(value = 20, message = "最少人数不能超过20")
    private Integer playerCountMin;

    @NotNull(message = "最多人数不能为空")
    @Min(value = 1, message = "最多人数必须大于等于1")
    @Max(value = 20, message = "最多人数不能超过20")
    private Integer playerCountMax;

    @NotNull(message = "时长不能为空")
    @DecimalMin(value = "0.5", message = "时长最少0.5小时")
    @DecimalMax(value = "24", message = "时长最多24小时")
    private BigDecimal duration;

    @NotNull(message = "难度不能为空")
    private Difficulty difficulty;

    @NotNull(message = "是否需要DM不能为空")
    private YesNoEnum dmRequired;

    @NotNull(message = "是否有NPC不能为空")
    private YesNoEnum hasNpc;

    @Size(max = 5000, message = "剧情简介不能超过5000个字符")
    private String plotSummary;

    @Size(max = 1000, message = "亮点不能超过1000个字符")
    private String highlights;

    @Min(value = 0, message = "催泪指数必须在0-5之间")
    @Max(value = 5, message = "催泪指数必须在0-5之间")
    private Integer tearIndex;

    @Min(value = 0, message = "恐怖指数必须在0-5之间")
    @Max(value = 5, message = "恐怖指数必须在0-5之间")
    private Integer horrorIndex;

    @Min(value = 0, message = "推理指数必须在0-5之间")
    @Max(value = 5, message = "推理指数必须在0-5之间")
    private Integer reasoningIndex;

    @Min(value = 0, message = "沉浸指数必须在0-5之间")
    @Max(value = 5, message = "沉浸指数必须在0-5之间")
    private Integer immersionIndex;

    private String roleDescriptions;

    @Size(max = 100, message = "发行方不能超过100个字符")
    private String publisher;

    @DecimalMin(value = "0", message = "价格不能为负数")
    private BigDecimal price;

    private ScriptStatus status;

    private String images;

    private String tags;
}
