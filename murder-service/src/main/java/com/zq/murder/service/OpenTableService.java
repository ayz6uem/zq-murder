package com.zq.murder.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.murder.entity.OpenTable;
import com.zq.murder.entity.dto.OpenTableDTO;

import java.util.List;

public interface OpenTableService {

    Page<OpenTable> getOpenTables(int current, int size, Long storeId, Long scriptId);

    OpenTable getOpenTableById(Long id);

    OpenTable createOpenTable(OpenTableDTO openTableDTO, Long creatorId);

    void joinOpenTable(Long openTableId, Long playerId, String playerName, String playerPhone, String character);

    void closeOpenTable(Long openTableId);

    void cancelOpenTable(Long openTableId, Long operatorId);

    List<OpenTable> getMyOpenTables(Long playerId);

    void checkAndCloseIfFull(Long openTableId);
}
