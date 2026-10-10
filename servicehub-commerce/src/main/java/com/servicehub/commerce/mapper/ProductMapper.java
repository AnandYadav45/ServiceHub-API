package com.servicehub.commerce.mapper;

import com.servicehub.commerce.product.dto.ProductResponse;
import com.servicehub.commerce.product.dto.ProductSaveRequest;
import com.servicehub.commerce.product.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "brandName", source = "brand")
    @Mapping(target = "modelName", source = "model")
    Product toEntity(ProductSaveRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "brandName", source = "brand")
    @Mapping(target = "modelName", source = "model")
    void updateEntityFromRequest(ProductSaveRequest request, @MappingTarget Product product);

    @Mapping(target = "brand", source = "brandName")
    @Mapping(target = "model", source = "modelName")
    ProductResponse toResponse(Product product);
}
