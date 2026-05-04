package com.zq.murder.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.murder.entity.DM;

import java.util.List;

public interface DMService {

    Page<DM> getDMsByStore(Long storeId, int current, int size);

    DM getDMById(Long id);

    DM createDM(DM dm);

    DM updateDM(Long id, DM dm);

    void deleteDM(Long id);

    List<DM> getAvailableDMs(Long storeId);
}
