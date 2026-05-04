package com.zq.murder.common.enums;

import lombok.Getter;

@Getter
public enum ScriptType {
    MURDER_MYSTERY("硬核推理"),
    EMOTIONAL("情感沉浸"),
    HORROR("恐怖惊悚"),
    COMEDY("欢乐爆笑"),
    SUSPENSE("悬疑推理"),
    FANTASY("奇幻架空"),
    HISTORICAL("历史题材"),
    SCI_FI("科幻未来");

    private final String description;

    ScriptType(String description) {
        this.description = description;
    }
}
