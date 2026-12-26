package com.nadyagrishina.controller;

import com.nadyagrishina.dto.ProductDto;
import com.nadyagrishina.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@Controller
@RequestMapping("/products")
public class ProductController {
    private final CatalogService catalog;

    public ProductController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", catalog.products());
        model.addAttribute("categories", catalog.categories());
        return "products";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("product", new ProductDto(null, "", "", "", null, null, 0, List.of()));
        model.addAttribute("categories", catalog.categories());
        return "create-product";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable long id, Model model) {
        model.addAttribute("product", catalog.findProductById(id));
        model.addAttribute("categories", catalog.categories());
        return "create-product";
    }

    @PostMapping
    public String product(@ModelAttribute("product") ProductDto input, @RequestParam(defaultValue = "false") boolean overview) {
        catalog.saveProduct(input);
        return overview ? "redirect:/" : "redirect:/products";
    }
}
