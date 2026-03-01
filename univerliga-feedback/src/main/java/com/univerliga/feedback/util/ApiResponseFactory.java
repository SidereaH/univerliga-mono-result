package com.univerliga.feedback.util;

import com.univerliga.feedback.dto.ApiMeta;
import com.univerliga.feedback.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
public class ApiResponseFactory {

    private final String version;

    public ApiResponseFactory(@Value("${app.version:0.1.0}") String version) {
        this.version = version;
    }

    public <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(data, new ApiMeta(RequestIdContext.get(), OffsetDateTime.now().toString(), "v1"));
    }

    public String version() {
        return version;
    }
}
