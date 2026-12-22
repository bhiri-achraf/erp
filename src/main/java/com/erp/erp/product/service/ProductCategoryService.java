package com.erp.erp.product.service;

import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.product.dto.CreateProductCategory;
import com.erp.erp.product.dto.ProductCategoryResponse;
import com.erp.erp.product.entity.ProductCategory;
import com.erp.erp.product.repository.ProductCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductCategoryService {
    private final ProductCategoryRepository productCategoryRepository;

    public List<ProductCategoryResponse> findAll(){
        return productCategoryRepository.findAll(Sort.by("name")).stream()
                .map(ProductCategoryResponse::from)
                .toList();
    }

    @Transactional
    public ProductCategoryResponse create(CreateProductCategory request){
        String name = request.name().trim();
        ProductCategory parent = request.parentId() == null ? null:
                productCategoryRepository.findById(request.parentId())
                .orElseThrow(()-> {throw new NotFoundException("Parent category not found");
                });
        if(productCategoryRepository.existsByNameIgnoreCaseAndParentId(name, request.parentId())){
            throw new ConflictException("Parent category already exists");
        }
        ProductCategory category = new ProductCategory();
        category.setName(name);
        category.setParent(parent);
        return ProductCategoryResponse.from(productCategoryRepository.save(category));
    }
}
