package com.zq.murder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zq.murder.common.enums.BookingStatus;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_player_booking")
public class PlayerBooking implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sessionId;

    private Long playerId;

    private String playerName;

    private String playerPhone;

    private String characterAssigned;

    private BookingStatus status;

    private BigDecimal paidAmount;

    private LocalDateTime paidAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
