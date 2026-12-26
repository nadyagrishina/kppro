package com.nadyagrishina.controller;

import com.nadyagrishina.dto.WarehouseDto;
import com.nadyagrishina.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@Controller
@RequestMapping("/warehouses")
public class WarehouseController {
    private final WarehouseService inventory;
    private final StockSummary summary;

    public WarehouseController(WarehouseService inventory, StockSummary summary) {
        this.inventory = inventory;
        this.summary = summary;
    }

    @GetMapping
    public String list(Model model) {
        summary.addTo(model);
        return "warehouses";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("warehouse", new WarehouseDto(null, "", ""));
        return "create-warehouse";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable long id, Model model) {
        model.addAttribute("warehouse", inventory.findWarehouseById(id));
        return "create-warehouse";
    }

    @PostMapping
    public String warehouse(@ModelAttribute("warehouse") WarehouseDto input) {
        inventory.save(input);
        return "redirect:/warehouses";
    }
}
