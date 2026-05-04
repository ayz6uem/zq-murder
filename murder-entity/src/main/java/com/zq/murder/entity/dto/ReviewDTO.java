package com.zq.murder.entity.dto;

import com.zq.murder.common.enums.YesNoEnum;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.io.Serializable;

@Data
public class ReviewDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotNull(message = "剧本ID不能为空")
    private Long scriptId;

    private Long playerId;

    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分必须在1-5之间")
    @Max(value = 5, message = "评分必须在1-5之间")
    private Integer rating;

    private String dimensions;

    @Size(max = 2000, message = "评价内容不能超过2000个字符")
    private String content;

    private YesNoEnum hasSpoiler;
}
