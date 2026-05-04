package com.zq.murder.common.enums;

import lombok.Getter;

@Getter
public enum Difficulty {
    EASY(1, "简单"),
    NORMAL(2, "普通"),
    MEDIUM(3, "中等"),
    HARD(4, "困难"),
    EXPERT(5, "专家");

    private final int level;
    private final String description;

    Difficulty(int level, String description) {
        this.level = level;
        this.description = description;
    }

    public static Difficulty fromLevel(int level) {
        for (Difficulty d : values()) {
            if (d.level == level) {
                return d;
            }
        }
        return NORMAL;
    }
}
