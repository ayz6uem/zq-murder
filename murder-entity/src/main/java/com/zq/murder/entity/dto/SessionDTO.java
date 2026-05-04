package com.zq.murder.entity.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class SessionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotNull(message = "门店ID不能为空")
    private Long storeId;

    @NotNull(message = "房间ID不能为空")
    private Long roomId;

    @NotNull(message = "剧本ID不能为空")
    private Long scriptId;

    @NotNull(message = "场次日期不能为空")
    private LocalDate sessionDate;

    @NotNull(message = "开始时间不能为空")
    private LocalTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalTime endTime;

    private Long dmId;

    @NotNull(message = "玩家数量不能为空")
    @Min(value = 1, message = "玩家数量必须大于等于1")
    private Integer playerCount;

    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0", message = "单价不能为负数")
    private BigDecimal pricePerPlayer;

    private BigDecimal totalPrice;

    @Size(max = 500, message = "备注不能超过500个字符")
    private String notes;
}
