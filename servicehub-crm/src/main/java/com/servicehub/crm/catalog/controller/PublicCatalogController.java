package com.servicehub.crm.catalog.controller;

import com.servicehub.common.dto.ApiResponse;
import com.servicehub.crm.catalog.dto.CategoryResponse;
import com.servicehub.crm.catalog.dto.SubCategoryResponse;
import com.servicehub.crm.catalog.service.CategoryService;
import com.servicehub.crm.catalog.service.SubCategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
public class PublicCatalogController {

    private final CategoryService categoryService;
    private final SubCategoryService subCategoryService;

    public PublicCatalogController(CategoryService categoryService, SubCategoryService subCategoryService) {
        this.categoryService = categoryService;
        this.subCategoryService = subCategoryService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> listCategories() {
        return ResponseEntity.ok(ApiResponse.success(categoryService.findAll()));
    }

    @GetMapping("/{categoryId}/subcategories")
    public ResponseEntity<ApiResponse<List<SubCategoryResponse>>> listSubCategories(@PathVariable Long categoryId) {
        return ResponseEntity.ok(ApiResponse.success(subCategoryService.findByCategoryId(categoryId)));
    }
}
