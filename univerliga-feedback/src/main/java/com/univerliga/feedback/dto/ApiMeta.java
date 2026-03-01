package com.univerliga.feedback.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response metadata")
public record ApiMeta(
        @Schema(example = "d290f1ee-6c54-4b01-90e6-d701748f0851") String requestId,
        @Schema(example = "2026-02-28T10:15:30Z") String timestamp,
        @Schema(example = "v1") String version
) {
}
