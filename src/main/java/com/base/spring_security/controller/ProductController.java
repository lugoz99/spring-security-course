package com.base.spring_security.controller;


import com.base.spring_security.dto.ProductDto;
import com.base.spring_security.persistence.entity.Product;
import com.base.spring_security.service.ProductService;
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
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    @PreAuthorize("hasAnyRole('ADMINISTRATOR','ASSISTANT_ADMINISTRATOR'")
    @GetMapping
    public ResponseEntity<@NonNull Page<Product>>findAll(Pageable pageable){
        // numero pagina, size por cada pagina
        Page<@NonNull Product> productPage = productService.findAll(pageable);
        if(productPage.hasContent()){
            return ResponseEntity.ok(productPage);

        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product>findById(@PathVariable Long id){
        // numero pagina, size por cada pagina
        Optional<Product> product = productService.findOneById(id);
        return product.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Product>save(@RequestBody @Valid ProductDto productDto){
        Product product = this.productService.saveProduct(productDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product>update(@RequestBody @Valid ProductDto productDto,Long id){
        Product product = this.productService.updateProduct(productDto,id);
        return ResponseEntity.status(HttpStatus.CREATED).body(product);

    }


    @PreAuthorize("hasRole('ADMINISTRATOR')")
    @PutMapping("/{productId}/disabled")
    public ResponseEntity<Product> disableOneProduct(@PathVariable Long productId){
        Product product = productService.disabledOneById(productId);
        return ResponseEntity.ok(product);
    }
}
