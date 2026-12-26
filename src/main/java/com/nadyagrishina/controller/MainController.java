package com.nadyagrishina.controller;

import com.nadyagrishina.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@Controller
public class MainController {
    private final CatalogService catalog;
    private final StockSummary summary;

    public MainController(CatalogService catalog, StockSummary summary) {
        this.catalog = catalog;
        this.summary = summary;
    }

    @GetMapping({"/", "/index.html"})
    public String index(Model model) {
        model.addAttribute("products", catalog.products());
        summary.addTo(model);
        return "index";
    }
}
