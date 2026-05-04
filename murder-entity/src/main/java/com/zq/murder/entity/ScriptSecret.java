package com.zq.murder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zq.murder.common.enums.AccessLevel;
import com.zq.murder.common.enums.SecretType;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("t_script_secret")
public class ScriptSecret implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long scriptId;

    private String content;

    private SecretType type;

    private AccessLevel accessLevel;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
