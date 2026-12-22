package com.erp.erp.product.service;

import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.product.dto.CreateProduct;
import com.erp.erp.product.dto.ProductResponse;
import com.erp.erp.product.dto.UpdateProduct;
import com.erp.erp.product.entity.Product;
import com.erp.erp.product.repository.ProductCategoryRepository;
import com.erp.erp.product.repository.ProductRepository;
import com.erp.erp.taxrate.repository.TaxRateRepository;
import com.erp.erp.units.repository.UnitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {
    public static final Map<String,String> SORTABLE = Map.of(
            "sku","sku",
            "name","name",
            "salePrice","salePrice"
    );
    private final ProductRepository productRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final UnitRepository unitRepository;
    private final TaxRateRepository taxRateRepository;

    public PageResponse<ProductResponse> findAll(int page,int size,String sort){
        Pageable pageable  = Paging.of(page,size,sort,SORTABLE, Sort.by("name"));
        return PageResponse.from(productRepository.findAll(pageable).map(ProductResponse::from));
    }

    @Transactional
    public ProductResponse create(CreateProduct request){
        String sku = request.sku().trim().toUpperCase(Locale.ROOT);
        if(productRepository.existsBySku(sku)){
            throw new ConflictException("sku already exists");
        }
        Product product = new Product();
        product.setSku(sku);
        apply(product,request);
        return ProductResponse.from(productRepository.save(product));
    }
    @Transactional
    public ProductResponse update(Long id, UpdateProduct request){
        Product product = productRepository.findById(id).
                orElseThrow(()->new NotFoundException("product not found"));
        if(product.getLockVersion() != request.lockVersion()){
            throw new ConflictException("Someone else changed this product.Reload it and try again");
        }
        String sku = request.product().sku().trim().toUpperCase(Locale.ROOT);
        if(productRepository.existsBySkuAndIdNot(sku,id)){
            throw new ConflictException("sku already exists");
        }
        product.setSku(sku);
        product.setActive(request.active());
        apply(product,request.product());
        return ProductResponse.from(productRepository.saveAndFlush(product));
    }

    private void apply(Product product, CreateProduct request) {
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setType(request.type());
        product.setCategory(request.categoryId() == null ? null
                : productCategoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new NotFoundException("Category not found")));
        product.setUom(unitRepository.findById(request.uomId())
                .orElseThrow(() -> new NotFoundException("Unit not found")));
        product.setTaxRate(taxRateRepository.findById(request.taxRateId())
                .orElseThrow(() -> new NotFoundException("Tax not found")));
        product.setSalePrice(request.salePrice());
        product.setPurchasePrice(request.purchasePrice());
        product.setReorderLevel(request.reorderLevel());
    }
}
