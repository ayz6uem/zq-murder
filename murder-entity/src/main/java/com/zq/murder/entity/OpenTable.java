package com.zq.murder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zq.murder.common.enums.OpenTableStatus;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("t_open_table")
public class OpenTable implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sessionId;

    private Long storeId;

    private Long scriptId;

    private LocalDate sessionDate;

    private LocalTime startTime;

    private Integer currentPlayers;

    private Integer neededPlayers;

    private BigDecimal pricePerPlayer;

    private OpenTableStatus status;

    private String description;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
