package com.nadyagrishina.controller;

import com.nadyagrishina.service.StockService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
public class StockController {
    private final StockService service;

    public StockController(StockService service) {
        this.service = service;
    }

    @GetMapping("/api/stock")
    public List<StockService.ProductStock> stock() {
        return service.overview();
    }
}
