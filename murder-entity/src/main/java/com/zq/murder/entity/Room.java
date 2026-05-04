package com.zq.murder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zq.murder.common.enums.RoomStatus;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("t_room")
public class Room implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long storeId;

    private String name;

    private String theme;

    private Integer capacity;

    private String supportedScriptTypes;

    private String equipment;

    private RoomStatus status;

    private String images;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
