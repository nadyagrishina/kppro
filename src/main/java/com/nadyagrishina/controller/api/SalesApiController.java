package com.nadyagrishina.controller.api;

import com.nadyagrishina.dto.CustomerDto;
import com.nadyagrishina.dto.OrderDto;
import com.nadyagrishina.dto.OrderRequest;
import com.nadyagrishina.dto.RevenueDto;
import com.nadyagrishina.service.SalesService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api")
public class SalesApiController {
    private final SalesService service;

    public SalesApiController(SalesService service) {
        this.service = service;
    }

    @GetMapping("/customers")
    public List<CustomerDto> customers() {
        return service.customers();
    }

    @PostMapping("/customers")
    public void save(@RequestBody CustomerDto customer) {
        service.save(customer);
    }

    @GetMapping("/orders")
    public List<OrderDto> orders() {
        return service.orders();
    }

    @PostMapping("/orders")
    public long accept(@RequestBody OrderRequest order) {
        return service.accept(order);
    }

    @PostMapping("/orders/{id}/{status}")
    public void change(@PathVariable long id, @PathVariable String status) {
        service.change(id, status);
    }

    @GetMapping("/report")
    public List<RevenueDto> report(@RequestParam YearMonth month) {
        return service.report(month);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> invalid(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> duplicate() {
        return ResponseEntity.status(409).body("E-mail už existuje.");
    }
}
