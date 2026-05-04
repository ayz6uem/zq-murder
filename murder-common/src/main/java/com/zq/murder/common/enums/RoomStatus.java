package com.zq.murder.common.enums;

import lombok.Getter;

@Getter
public enum RoomStatus {
    AVAILABLE("可使用"),
    MAINTENANCE("维护中"),
    OCCUPIED("已占用");

    private final String description;

    RoomStatus(String description) {
        this.description = description;
    }
}
