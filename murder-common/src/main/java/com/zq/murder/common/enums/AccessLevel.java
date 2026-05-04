package com.zq.murder.common.enums;

import lombok.Getter;

@Getter
public enum AccessLevel {
    DMASTER("DM专属"),
    FULL_ACCESS("完全访问");

    private final String description;

    AccessLevel(String description) {
        this.description = description;
    }
}
