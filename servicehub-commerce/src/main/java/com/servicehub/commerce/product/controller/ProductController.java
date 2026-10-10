package com.servicehub.commerce.product.controller;


import com.servicehub.commerce.restClient.VendorValidator;
import com.servicehub.common.dto.ApiResponse;
import com.servicehub.commerce.product.dto.ProductResponse;
import com.servicehub.commerce.product.dto.ProductSaveRequest;
import com.servicehub.commerce.product.service.ProductService;
import com.servicehub.common.dto.PagedResponse;
import com.servicehub.common.mapper.PageMapper;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/products")
@PreAuthorize("hasRole('ADMIN')")
public class ProductController {

    private final ProductService productService;
    private final VendorValidator vendorValidator;

    public ProductController(ProductService productService, VendorValidator vendorValidator) {
        this.productService = productService;
        this.vendorValidator = vendorValidator;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> save(@Valid @RequestBody ProductSaveRequest request) {
        vendorValidator.assertActiveVendor(request.vendorId());
        ProductResponse response = productService.save(request);
        HttpStatus status = request.id() == null ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(productService.getById(id)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<ProductResponse>>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        int cappedSize = Math.min(size, 100);   // the cap flagged back in the pre-flight checklist — now actually enforced
        Page<ProductResponse> result = productService.list(PageRequest.of(page, cappedSize, Sort.by("createdAt").descending()));
        return ResponseEntity.ok(ApiResponse.success(PageMapper.from(result)));
    }




}
