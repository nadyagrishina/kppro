package com.nadyagrishina.service;

import com.nadyagrishina.dto.ProductStockDto;

import java.util.List;

public interface StockService {
    List<ProductStockDto> overview();
}
