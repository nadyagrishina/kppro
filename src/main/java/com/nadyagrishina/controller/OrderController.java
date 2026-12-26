package com.nadyagrishina.controller;

import com.nadyagrishina.dto.OrderItemDto;
import com.nadyagrishina.dto.OrderRequest;
import com.nadyagrishina.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@Controller
@RequestMapping("/orders")
public class OrderController {
    private final SalesService sales;
    private final CatalogService catalog;
    private final StockSummary summary;

    public OrderController(SalesService sales, CatalogService catalog, StockSummary summary) {
        this.sales = sales;
        this.catalog = catalog;
        this.summary = summary;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("orders", sales.orders());
        model.addAttribute("statuses", Map.of("ACCEPTED", "Přijatá", "PAID", "Zaplacená",
                "SHIPPED", "Odeslaná", "CANCELLED", "Zrušená"));
        return "orders";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("customers", sales.customers());
        model.addAttribute("products", catalog.products());
        summary.addTo(model);
        return "create-order";
    }

    @PostMapping
    public String order(@RequestParam long customerId, @RequestParam List<Long> productId,
                        @RequestParam List<Integer> quantity) {
        if (productId.size() != quantity.size() || productId.stream().anyMatch(Objects::isNull)
                || quantity.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Zkontrolujte položky objednávky.");
        }
        List<OrderItemDto> items = new ArrayList<>();
        for (int i = 0; i < productId.size(); i++) {
            items.add(new OrderItemDto(productId.get(i), quantity.get(i)));
        }
        sales.accept(new OrderRequest(customerId, items));
        return "redirect:/orders";
    }

    @PostMapping("/{id}/{status}")
    public String change(@PathVariable long id, @PathVariable String status) {
        sales.change(id, status);
        return "redirect:/orders";
    }
}
