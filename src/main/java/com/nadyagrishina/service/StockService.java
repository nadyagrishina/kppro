package com.nadyagrishina.service;

import com.nadyagrishina.repository.StockRepository;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class StockService {
    private final StockRepository repository;

    public StockService(StockRepository repository) {
        this.repository = repository;
    }

    public record ProductStock(String sku, String name, Map<String, Long> warehouses,
                               long total, long toOrder) {}

    public List<ProductStock> overview() {
        Map<String, List<StockRepository.Row>> groups = new LinkedHashMap<>();
        for (var row : repository.findStock()) {
            groups.computeIfAbsent(row.sku(), key -> new ArrayList<>()).add(row);
        }
        List<ProductStock> result = new ArrayList<>();
        for (var rows : groups.values()) {
            var product = rows.getFirst();
            Map<String, Long> quantities = new LinkedHashMap<>();
            long total = 0;
            for (var row : rows) {
                quantities.put(row.warehouse(), row.quantity());
                total += row.quantity();
            }
            result.add(new ProductStock(product.sku(), product.product(), quantities,
                    total, shortage(product.minimum(), total)));
        }
        return result;
    }

    static long shortage(int minimum, long total) {
        return Math.max(0, minimum - total);
    }
}
