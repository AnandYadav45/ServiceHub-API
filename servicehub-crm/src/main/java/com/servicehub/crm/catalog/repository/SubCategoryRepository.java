package com.servicehub.crm.catalog.repository;

import com.servicehub.crm.catalog.entity.SubCategory;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubCategoryRepository extends JpaRepository<SubCategory, Long> {

    @EntityGraph(attributePaths = {"category"})
    List<SubCategory> findByCategoryId(Long categoryId);

    @Override
    @EntityGraph(attributePaths = {"category"})
    List<SubCategory> findAll();
}
