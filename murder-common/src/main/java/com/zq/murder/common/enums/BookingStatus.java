package com.zq.murder.common.enums;

import lombok.Getter;

@Getter
public enum BookingStatus {
    CONFIRMED("已确认"),
    CHECKED_IN("已签到"),
    CANCELLED("已取消"),
    NO_SHOW("未到场");

    private final String description;

    BookingStatus(String description) {
        this.description = description;
    }
}
