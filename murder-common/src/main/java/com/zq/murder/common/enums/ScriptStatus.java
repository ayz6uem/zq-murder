package com.zq.murder.common.enums;

import lombok.Getter;

@Getter
public enum ScriptStatus {
    AVAILABLE("可使用"),
    RETIRED("已下架"),
    UNAVAILABLE("暂不可用");

    private final String description;

    ScriptStatus(String description) {
        this.description = description;
    }
}
