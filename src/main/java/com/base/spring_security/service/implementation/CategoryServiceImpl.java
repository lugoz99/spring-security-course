package com.base.spring_security.service.implementation;

import com.base.spring_security.dto.CategoryDto;
import com.base.spring_security.exception.ObjectNotFoundException;
import com.base.spring_security.persistence.entity.Category;
import com.base.spring_security.persistence.repository.CategoryRepository;
import com.base.spring_security.service.CategoryService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@AllArgsConstructor
@Service
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;

    @Override
    public Page<Category> findAll(Pageable pageable) {
        return categoryRepository.findAll(pageable);
    }

    @Override
    public Optional<Category> findOneById(Long id) {
        return categoryRepository.findById(id);
    }

    @Override
    public Category saveCategory(CategoryDto categoryDto) {
        Category category = Category.
                builder()
                .name(categoryDto.name())
                .status(Category.CategoryStatus.ENABLED)
                .build();
        return categoryRepository.save(category);
    }

    @Override
    public Category updateCategory(CategoryDto categoryDto, Long id) {
        Category categoryFromDb = this.categoryRepository.findById(id)
                .orElseThrow(()->new ObjectNotFoundException("Category not found!"));
        categoryFromDb.setName(categoryDto.name());
        categoryFromDb.setStatus(Category.CategoryStatus.ENABLED);
        return categoryRepository.save(categoryFromDb);
    }

    @Override
    public Category disabledOneById(Long categoryId) {
        Category categoryFromDb = this.categoryRepository.findById(categoryId)
                .orElseThrow(()->new ObjectNotFoundException("Category not found!"));
        categoryFromDb.setStatus(Category.CategoryStatus.DISABLED);
        return categoryRepository.save(categoryFromDb);
    }
}
