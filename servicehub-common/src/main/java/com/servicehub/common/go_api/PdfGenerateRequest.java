package com.servicehub.common.go_api;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PdfGenerateRequest(
        @JsonProperty("input_file")
        String inputFile,

        @JsonProperty("output_file")
        String outputFile,

        @JsonProperty("file_type")
        String fileType,
        @JsonProperty("file_path")
        String filePath
) {
}
