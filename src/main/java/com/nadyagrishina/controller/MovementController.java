package com.nadyagrishina.controller;

import com.nadyagrishina.dto.MovementRequest;
import com.nadyagrishina.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@Controller
public class MovementController {
    private final WarehouseService inventory;
    private final CatalogService catalog;
    private final StockSummary summary;

    public MovementController(WarehouseService inventory, CatalogService catalog, StockSummary summary) {
        this.inventory = inventory;
        this.catalog = catalog;
        this.summary = summary;
    }

    @GetMapping("/movements")
    public String list(Model model) {
        model.addAttribute("movements", inventory.history());
        model.addAttribute("warehouses", inventory.warehouses());
        return "movements";
    }

    @GetMapping("/movements/create")
    public String create(@RequestParam MovementRequest.Kind kind, Model model) {
        String title = switch (kind) {
            case RECEIPT -> "Příjem";
            case TRANSFER -> "Přesun";
            case ADJUSTMENT -> "Inventura";
        };
        model.addAttribute("title", title);
        model.addAttribute("transfer", kind == MovementRequest.Kind.TRANSFER);
        model.addAttribute("adjustment", kind == MovementRequest.Kind.ADJUSTMENT);
        model.addAttribute("movement", new MovementRequest(kind, 0, 0, null, null, ""));
        model.addAttribute("products", catalog.products());
        summary.addTo(model);
        return "create-movement";
    }

    @PostMapping("/movements")
    public String movement(@ModelAttribute MovementRequest input) {
        inventory.record(input);
        return "redirect:/movements";
    }
}
