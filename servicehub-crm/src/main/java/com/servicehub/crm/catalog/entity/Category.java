package com.servicehub.crm.catalog.entity;


import com.servicehub.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table( name = "category",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "idx_category_name_slug",
                        columnNames = "category_name, slug_name"
                )
        })
@Getter @Setter
@NoArgsConstructor
public class Category extends BaseEntity {
    @Column(name = "category_name", nullable = false, unique = true, length = 200)
    private String name;

    @Column(name = "slug_name", nullable = false, unique = true, length = 200)
    private String slug;
}

