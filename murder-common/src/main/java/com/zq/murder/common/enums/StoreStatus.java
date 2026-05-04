package com.zq.murder.common.enums;

import lombok.Getter;

@Getter
public enum StoreStatus {
    ACTIVE("营业中"),
    INACTIVE("已停业");

    private final String description;

    StoreStatus(String description) {
        this.description = description;
    }
}
