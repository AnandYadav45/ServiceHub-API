package com.servicehub.crm.catalog.controller;

import com.servicehub.common.dto.ApiResponse;
import com.servicehub.crm.catalog.dto.SubCategoryResponse;
import com.servicehub.crm.catalog.service.SubCategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/subcategories")
public class PublicSubCategoryController {

    private final SubCategoryService subCategoryService;

    public PublicSubCategoryController(SubCategoryService subCategoryService) {
        this.subCategoryService = subCategoryService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SubCategoryResponse>>> list(
            @RequestParam(required = false) Long categoryId) {
        List<SubCategoryResponse> result = categoryId != null
                ? subCategoryService.findByCategoryId(categoryId)
                : subCategoryService.findAll();
        return ResponseEntity.ok(ApiResponse.success(result));
    }
}
