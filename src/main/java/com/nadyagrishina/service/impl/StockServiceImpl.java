package com.nadyagrishina.service.impl;

import com.nadyagrishina.service.StockService;

import com.nadyagrishina.dto.ProductStockDto;
import com.nadyagrishina.repository.MovementRepository;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StockServiceImpl implements StockService {
    private final MovementRepository repository;

    public StockServiceImpl(MovementRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<ProductStockDto> overview() {
        Map<String, List<MovementRepository.StockRow>> groups = new LinkedHashMap<>();
        for (var row : repository.findStock()) {
            groups.computeIfAbsent(row.sku(), key -> new ArrayList<>()).add(row);
        }

        List<ProductStockDto> result = new ArrayList<>();
        for (var rows : groups.values()) {
            var product = rows.getFirst();
            Map<String, Long> quantities = new LinkedHashMap<>();
            long total = 0;
            for (var row : rows) {
                quantities.put(row.warehouse(), row.quantity());
                total += row.quantity();
            }
            result.add(new ProductStockDto(product.sku(), product.product(), quantities,
                    total, shortage(product.minimum(), total)));
        }

        return result;
    }

    static long shortage(int minimum, long total) {
        return Math.max(0, minimum - total);
    }
}
