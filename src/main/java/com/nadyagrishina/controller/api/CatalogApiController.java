package com.nadyagrishina.controller.api;

import com.nadyagrishina.dto.CategoryDto;
import com.nadyagrishina.dto.ProductDto;
import com.nadyagrishina.service.CatalogService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogApiController {
    private final CatalogService service;

    public CatalogApiController(CatalogService service) {
        this.service = service;
    }

    @GetMapping("/products")
    public List<ProductDto> products() {
        return service.products();
    }

    @GetMapping("/categories")
    public List<CategoryDto> categories() {
        return service.categories();
    }

    @PostMapping("/products")
    public void saveProduct(@RequestBody ProductDto product) {
        service.saveProduct(product);
    }

    @PostMapping("/categories")
    public void saveCategory(@RequestBody CategoryDto category) {
        service.saveCategory(category);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> invalid(IllegalArgumentException error) {
        return ResponseEntity.badRequest().body(error.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> duplicate() {
        return ResponseEntity.status(409).body("Kód produktu nebo název kategorie už existuje.");
    }
}
