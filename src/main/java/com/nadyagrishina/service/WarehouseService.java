package com.nadyagrishina.service;

import com.nadyagrishina.dto.MovementDto;
import com.nadyagrishina.dto.MovementRequest;
import com.nadyagrishina.dto.WarehouseDto;

import java.util.List;

public interface WarehouseService {
    List<WarehouseDto> warehouses();

    List<MovementDto> history();

    void save(WarehouseDto w);

    void record(MovementRequest request);

    WarehouseDto findWarehouseById(long id);
}
