package com.nadyagrishina.controller;

import com.nadyagrishina.dto.ProductStockDto;
import com.nadyagrishina.service.*;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class StockSummary {
    private final WarehouseService inventory;
    private final StockService stock;

    public StockSummary(WarehouseService inventory, StockService stock) {
        this.inventory = inventory;
        this.stock = stock;
    }

    public void addTo(Model model) {
        var warehouses = inventory.warehouses();
        Map<String, Long> totals = new LinkedHashMap<>();
        Map<String, ProductStockDto> balances = new HashMap<>();
        for (var warehouse : warehouses) {
            totals.put(warehouse.name(), 0L);
        }
        for (var balance : stock.overview()) {
            balances.put(balance.sku(), balance);
            balance.warehouses().forEach((name, count) -> totals.merge(name, count, Long::sum));
        }
        model.addAttribute("warehouses", warehouses);
        model.addAttribute("balances", balances);
        model.addAttribute("totals", totals);
        model.addAttribute("total", totals.values().stream().mapToLong(Long::longValue).sum());
        model.addAttribute("low", balances.values().stream().filter(b -> b.toOrder() > 0).count());
    }
}
