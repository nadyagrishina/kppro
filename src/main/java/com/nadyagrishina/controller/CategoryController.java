package com.nadyagrishina.controller;

import com.nadyagrishina.dto.CategoryDto;
import com.nadyagrishina.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@Controller
@RequestMapping("/categories")
public class CategoryController {
    private final CatalogService catalog;

    public CategoryController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("categories", catalog.categories());
        var products = catalog.products();
        Map<Long, Long> counts = new HashMap<>();
        for (var product : products) {
            for (Long id : product.categoryIds()) {
                counts.merge(id, 1L, Long::sum);
            }
        }
        model.addAttribute("counts", counts);
        return "categories";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("category", new CategoryDto(null, ""));
        return "create-category";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable long id, Model model) {
        model.addAttribute("category", catalog.findCategoryById(id));
        return "create-category";
    }

    @PostMapping
    public String category(@ModelAttribute("category") CategoryDto input) {
        catalog.saveCategory(input);
        return "redirect:/categories";
    }
}
