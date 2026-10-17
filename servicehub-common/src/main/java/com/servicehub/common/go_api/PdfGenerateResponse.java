package com.servicehub.common.go_api;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;

public record PdfGenerateResponse(
        @JsonProperty("ID")
        Long id,

        @JsonProperty("CreatedAt")
        OffsetDateTime createdAt,

        @JsonProperty("UpdatedAt")
        OffsetDateTime updatedAt,

        @JsonProperty("DeletedAt")
        OffsetDateTime deletedAt,

        @JsonProperty("input_file")
        String inputFile,

        @JsonProperty("output_file")
        String outputFile,

        @JsonProperty("file_type")
        String fileType
) {
}
