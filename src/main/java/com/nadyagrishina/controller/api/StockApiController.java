package com.nadyagrishina.controller.api;

import com.nadyagrishina.dto.ProductStockDto;
import com.nadyagrishina.service.StockService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class StockApiController {
    private final StockService service;

    public StockApiController(StockService service) {
        this.service = service;
    }

    @GetMapping("/api/stock")
    public List<ProductStockDto> stock() {
        return service.overview();
    }
}
