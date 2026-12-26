package com.nadyagrishina.service.impl;

import com.nadyagrishina.service.CatalogService;

import com.nadyagrishina.dto.CategoryDto;
import com.nadyagrishina.dto.ProductDto;
import com.nadyagrishina.entity.Category;
import com.nadyagrishina.entity.Product;
import com.nadyagrishina.repository.CategoryRepository;
import com.nadyagrishina.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class CatalogServiceImpl implements CatalogService {
    private final CategoryRepository categories;
    private final ProductRepository products;

    public CatalogServiceImpl(CategoryRepository categories, ProductRepository products) {
        this.categories = categories;
        this.products = products;
    }

    @Override
    public List<CategoryDto> categories() {
        return categories.findAllByOrderByNameAsc().stream()
                .map(c -> new CategoryDto(c.getId(), c.getName())).toList();
    }

    @Override
    public List<ProductDto> products() {
        return products.findAllByOrderBySkuAsc().stream()
                .map(this::toProductDto).toList();
    }

    @Override
    @Transactional
    public void saveCategory(CategoryDto input) {
        var category = input.id() == null ? new Category() : categories.findById(input.id())
                .orElseThrow(() -> new IllegalArgumentException("Kategorie neexistuje."));
        category.setName(required(input.name(), 100));
        categories.saveAndFlush(category);
    }

    private String required(String value, int limit) {
        if (value == null || value.isBlank() || value.strip().length() > limit) {
            throw new IllegalArgumentException("Zkontrolujte název a povinná pole.");
        }

        return value.strip();
    }

    private boolean validPrice(BigDecimal price) {
        return price != null && price.signum() >= 0 && price.stripTrailingZeros().scale() <= 2
                && price.compareTo(new BigDecimal("10000000000")) < 0;
    }

    @Override
    @Transactional
    public void saveProduct(ProductDto input) {
        if (!validPrice(input.purchasePrice()) || !validPrice(input.salePrice())) {
            throw new IllegalArgumentException("Zadejte nezáporné ceny na nejvýše dvě desetinná místa.");
        }

        if (input.minimumStock() == null || input.minimumStock() < 0) {
            throw new IllegalArgumentException("Zadejte nezápornou minimální zásobu.");
        }

        var ids = input.categoryIds();
        if (ids == null || ids.isEmpty() || ids.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Vyberte alespoň jednu platnou kategorii.");
        }
        var uniqueIds = new HashSet<>(ids);
        var selected = categories.findAllById(uniqueIds);
        if (selected.size() != uniqueIds.size()) {
            throw new IllegalArgumentException("Kategorie neexistuje.");
        }

        var product = input.id() == null ? new Product() : products.lockById(input.id())
                .orElseThrow(() -> new IllegalArgumentException("Produkt neexistuje."));
        product.setSku(required(input.sku(), 50));
        product.setName(required(input.name(), 150));
        product.setDescription(Objects.requireNonNullElse(input.description(), "").strip());
        product.setPurchasePrice(input.purchasePrice());
        product.setSalePrice(input.salePrice());
        product.setMinimumStock(input.minimumStock());
        product.getCategories().clear();
        product.getCategories().addAll(selected);
        products.saveAndFlush(product);
    }

    private ProductDto toProductDto(Product p) {
        List<Long> ids = p.getCategories().stream().map(Category::getId).sorted().toList();
        return new ProductDto(p.getId(), p.getSku(), p.getName(), p.getDescription(),
                p.getPurchasePrice(), p.getSalePrice(), p.getMinimumStock(), ids);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDto findProductById(long id) {
        var p = products.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produkt neexistuje."));
        return toProductDto(p);
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryDto findCategoryById(long id) {
        var c = categories.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Kategorie neexistuje."));
        return new CategoryDto(c.getId(), c.getName());
    }
}
