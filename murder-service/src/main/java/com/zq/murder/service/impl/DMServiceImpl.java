package com.zq.murder.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zq.murder.common.enums.DMStatus;
import com.zq.murder.common.exception.BusinessException;
import com.zq.murder.dao.mapper.DMMapper;
import com.zq.murder.entity.DM;
import com.zq.murder.service.DMService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DMServiceImpl extends ServiceImpl<DMMapper, DM> implements DMService {

    @Override
    public Page<DM> getDMsByStore(Long storeId, int current, int size) {
        Page<DM> page = new Page<>(current, size);
        return this.page(page, new LambdaQueryWrapper<DM>()
                .eq(DM::getStoreId, storeId)
                .orderByAsc(DM::getName));
    }

    @Override
    public DM getDMById(Long id) {
        DM dm = this.getById(id);
        if (dm == null) {
            throw new BusinessException(404, "DM不存在");
        }
        return dm;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DM createDM(DM dm) {
        dm.setStatus(DMStatus.AVAILABLE);
        if (dm.getTotalSessions() == null) {
            dm.setTotalSessions(0);
        }
        this.save(dm);
        log.info("创建DM成功: id={}, name={}", dm.getId(), dm.getName());
        return dm;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DM updateDM(Long id, DM dm) {
        DM existingDM = getDMById(id);
        dm.setId(id);
        this.updateById(dm);
        log.info("更新DM成功: id={}", id);
        return dm;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDM(Long id) {
        DM dm = getDMById(id);
        if (DMStatus.BUSY.equals(dm.getStatus())) {
            throw new BusinessException("DM正在带场中，无法删除");
        }
        this.removeById(id);
        log.info("删除DM成功: id={}", id);
    }

    @Override
    public List<DM> getAvailableDMs(Long storeId) {
        return this.list(new LambdaQueryWrapper<DM>()
                .eq(DM::getStoreId, storeId)
                .eq(DM::getStatus, DMStatus.AVAILABLE)
                .orderByAsc(DM::getName));
    }
}
