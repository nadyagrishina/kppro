package com.nadyagrishina.controller.api;

import com.nadyagrishina.dto.MovementDto;
import com.nadyagrishina.dto.MovementRequest;
import com.nadyagrishina.dto.WarehouseDto;
import com.nadyagrishina.service.WarehouseService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class WarehouseApiController {
    private final WarehouseService service;

    public WarehouseApiController(WarehouseService service) {
        this.service = service;
    }

    @GetMapping("/warehouses")
    public List<WarehouseDto> warehouses() {
        return service.warehouses();
    }

    @PostMapping("/warehouses")
    public void save(@RequestBody WarehouseDto warehouse) {
        service.save(warehouse);
    }

    @GetMapping("/movements")
    public List<MovementDto> history() {
        return service.history();
    }

    @PostMapping("/movements")
    public void record(@RequestBody MovementRequest request) {
        service.record(request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> invalid(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> duplicate() {
        return ResponseEntity.status(409).body("Sklad s tímto názvem už existuje.");
    }
}
