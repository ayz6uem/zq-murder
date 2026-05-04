package com.zq.murder.common.enums;

import lombok.Getter;

@Getter
public enum OpenTableStatus {
    RECRUITING("招募中"),
    FULL("已满员"),
    CANCELLED("已取消"),
    STARTED("已开始");

    private final String description;

    OpenTableStatus(String description) {
        this.description = description;
    }
}
