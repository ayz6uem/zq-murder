package com.zq.murder.common.enums;

import lombok.Getter;

@Getter
public enum YesNoEnum {
    YES("是"),
    NO("否");

    private final String description;

    YesNoEnum(String description) {
        this.description = description;
    }

    public static YesNoEnum fromBoolean(boolean value) {
        return value ? YES : NO;
    }

    public boolean toBoolean() {
        return this == YES;
    }
}
