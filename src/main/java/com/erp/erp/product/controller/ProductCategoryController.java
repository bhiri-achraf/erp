package com.erp.erp.product.controller;

import com.erp.erp.product.dto.CreateProductCategory;
import com.erp.erp.product.dto.ProductCategoryResponse;
import com.erp.erp.product.entity.ProductCategory;
import com.erp.erp.product.service.ProductCategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product-categories")
@RequiredArgsConstructor
public class ProductCategoryController {

    private final ProductCategoryService productCategoryService;


    @GetMapping
    public List<ProductCategoryResponse> findAll() {
        return productCategoryService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ProductCategoryResponse create(@Valid @RequestBody CreateProductCategory request) {
        return productCategoryService.create(request);
    }
}
