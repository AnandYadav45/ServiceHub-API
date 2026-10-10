package com.servicehub.crm.mapper;

import com.servicehub.crm.vendor.dto.VendorResponse;
import com.servicehub.crm.vendor.dto.VendorSaveRequest;
import com.servicehub.crm.vendor.dto.VendorSummaryDto;
import com.servicehub.crm.vendor.entity.Vendor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.jmx.export.annotation.ManagedOperationParameters;

@Mapper(componentModel = "spring")
public interface VendorMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "version", ignore = true)
    Vendor toEntity(VendorSaveRequest request);
    VendorResponse toResponse(Vendor vendor);
    VendorSummaryDto toSummaryDto(Vendor vendor);
}
