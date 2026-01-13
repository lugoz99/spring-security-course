package com.base.spring_security.service;


import com.base.spring_security.dto.ProductDto;
import com.base.spring_security.persistence.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ProductService {
    Page<Product> findAll(Pageable pageable);
    Optional<Product> findOneById(Long id);
    Product saveProduct(ProductDto productDto);
    Product updateProduct(ProductDto productDto,Long id);
    Product disabledOneById(Long productId);

}
