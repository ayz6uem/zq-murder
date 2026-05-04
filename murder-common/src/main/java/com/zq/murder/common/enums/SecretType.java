package com.zq.murder.common.enums;

import lombok.Getter;

@Getter
public enum SecretType {
    PLOT_REVEAL("完整剧情/真相"),
    CLUE_CARD("线索卡"),
    DMASTER_GUIDE("DM手册"),
    EVIDENCE_CARD("证据卡"),
    CHARACTER_SECRET("角色秘密");

    private final String description;

    SecretType(String description) {
        this.description = description;
    }
}
