package com.base.spring_security.controller;

import com.base.spring_security.dto.CategoryDto;
import com.base.spring_security.persistence.entity.Category;
import com.base.spring_security.persistence.entity.Product;
import com.base.spring_security.service.CategoryService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;


@RestController
@AllArgsConstructor
@RequestMapping("/categories")
public class CategoryController {
    private final CategoryService categoryService;

    @PreAuthorize("hasAuthority('READ_ALL_CATEGORIES'")
    @GetMapping
    public ResponseEntity<@NonNull Page<Category>> findAll(Pageable pageable){
        Page<@NonNull Category> categoryPage = categoryService.findAll(pageable);
        if(categoryPage.hasContent()){
            return ResponseEntity.ok(categoryPage);

        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Category>findById(@PathVariable Long id){
        // numero pagina, size por cada pagina
        Optional<Category> category = categoryService.findOneById(id);
        return category.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasAuthority('CREATE_CATEGORY'")
    @PostMapping
    public ResponseEntity<Category>save(@RequestBody @Valid CategoryDto categoryDto){
        Category category = this.categoryService.saveCategory(categoryDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(category);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Category>update(@RequestBody @Valid CategoryDto categoryDto, Long id){
        Category category = this.categoryService.updateCategory(categoryDto,id);
        return ResponseEntity.status(HttpStatus.CREATED).body(category);

    }

    @PreAuthorize("hasAnyAuthorities('R','ASSISTANT_ADMINISTRATOR'")
    @PutMapping("/{categoryId}/disabled")
    public ResponseEntity<Category> disableOneCategory(@PathVariable Long categoryId){
        Category category = categoryService.disabledOneById(categoryId);
        return ResponseEntity.ok(category);
    }
}
