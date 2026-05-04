package com.zq.murder.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.murder.entity.Room;

import java.util.List;

public interface RoomService {

    List<Room> getRoomsByStore(Long storeId);

    Page<Room> getRoomsPage(int current, int size, Long storeId);

    Room getRoomById(Long id);

    Room createRoom(Room room);

    Room updateRoom(Long id, Room room);

    void deleteRoom(Long id);
}
