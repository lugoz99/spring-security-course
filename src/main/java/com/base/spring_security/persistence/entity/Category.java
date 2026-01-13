package com.base.spring_security.persistence.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(name = "categories")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(name = "status", columnDefinition = "VARCHAR(10)")
    @Enumerated(EnumType.STRING)
    private Category.CategoryStatus status = CategoryStatus.ENABLED;

    public static enum CategoryStatus {
        ENABLED,
        DISABLED
    }
}
