package com.base.spring_security.service;

import com.base.spring_security.dto.CategoryDto;
import com.base.spring_security.dto.ProductDto;
import com.base.spring_security.persistence.entity.Category;
import com.base.spring_security.persistence.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface CategoryService {

    Page<Category> findAll(Pageable pageable);
    Optional<Category> findOneById(Long id);
    Category saveCategory(CategoryDto categoryDto);
    Category updateCategory(CategoryDto categoryDto,Long id);
    Category disabledOneById(Long categoryId);

}
