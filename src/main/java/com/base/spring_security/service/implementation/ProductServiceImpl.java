package com.base.spring_security.service.implementation;


import com.base.spring_security.dto.CategoryDto;
import com.base.spring_security.dto.ProductDto;
import com.base.spring_security.exception.ObjectNotFoundException;
import com.base.spring_security.persistence.entity.Category;
import com.base.spring_security.persistence.entity.Product;
import com.base.spring_security.persistence.repository.ProductRepository;
import com.base.spring_security.service.ProductService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@AllArgsConstructor
@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    public Page<Product> findAll(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    @Override
    public Optional<Product> findOneById(Long id) {
        return productRepository.findById(id);
    }

    @Override
    public Product saveProduct(ProductDto productDto) {
        Product product = Product
                .builder()
                .name(productDto.name())
                .price(productDto.price())
                .build();
        Category category = Category.
                builder()
                .id(productDto.categoryId())
                .build();
        product.setCategory(category);
        return productRepository.save(product);
    }

    @Override
    public Product updateProduct(ProductDto productDto, Long id) {

        Product productFromDb = productRepository.findById(id).orElseThrow(()->new ObjectNotFoundException("Product not Found!"));

        productFromDb.setName(productDto.name());
        productFromDb.setPrice(productDto.price());
        Category category = Category.
                builder()
                .id(productDto.categoryId())
                .build();
        productFromDb.setCategory(category);
        return productRepository.save(productFromDb);
    }

    @Override
    public Product disabledOneById(Long productId) {
        Product productFromDb = productRepository.findById(productId).orElseThrow(()->new ObjectNotFoundException("Product not Found!"));
        productFromDb.setStatus(Product.ProductStatus.DISABLED);
        return productRepository.save(productFromDb);
    }
}
