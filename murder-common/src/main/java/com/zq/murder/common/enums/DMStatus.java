package com.zq.murder.common.enums;

import lombok.Getter;

@Getter
public enum DMStatus {
    AVAILABLE("空闲"),
    BUSY("带场中"),
    OFF_DUTY("休息中");

    private final String description;

    DMStatus(String description) {
        this.description = description;
    }
}
