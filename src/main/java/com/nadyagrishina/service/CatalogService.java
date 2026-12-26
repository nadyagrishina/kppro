package com.nadyagrishina.service;

import com.nadyagrishina.dto.CategoryDto;
import com.nadyagrishina.dto.ProductDto;

import java.util.List;

public interface CatalogService {
    List<CategoryDto> categories();

    List<ProductDto> products();

    void saveCategory(CategoryDto input);

    void saveProduct(ProductDto input);

    ProductDto findProductById(long id);

    CategoryDto findCategoryById(long id);
}
