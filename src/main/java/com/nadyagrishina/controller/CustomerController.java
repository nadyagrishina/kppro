package com.nadyagrishina.controller;

import com.nadyagrishina.dto.CustomerDto;
import com.nadyagrishina.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@Controller
@RequestMapping("/customers")
public class CustomerController {
    private final SalesService sales;

    public CustomerController(SalesService sales) {
        this.sales = sales;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("customers", sales.customers());
        return "customers";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("customer", new CustomerDto(null, "", ""));
        return "create-customer";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable long id, Model model) {
        model.addAttribute("customer", sales.findCustomerById(id));
        return "create-customer";
    }

    @PostMapping
    public String customer(@ModelAttribute("customer") CustomerDto input) {
        sales.save(input);
        return "redirect:/customers";
    }
}
