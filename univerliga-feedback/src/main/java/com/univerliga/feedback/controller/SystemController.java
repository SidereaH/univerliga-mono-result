package com.univerliga.feedback.controller;

import com.univerliga.feedback.config.AppProperties;
import com.univerliga.feedback.dto.ApiResponse;
import com.univerliga.feedback.dto.SystemVersionResponse;
import com.univerliga.feedback.util.ApiResponseFactory;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/system")
public class SystemController {

    private final ApiResponseFactory responseFactory;
    private final AppProperties appProperties;

    public SystemController(ApiResponseFactory responseFactory, AppProperties appProperties) {
        this.responseFactory = responseFactory;
        this.appProperties = appProperties;
    }

    @Operation(summary = "Service version")
    @GetMapping("/version")
    public ApiResponse<SystemVersionResponse> version() {
        return responseFactory.success(new SystemVersionResponse(
                "univerliga-feedback-service",
                appProperties.version(),
                appProperties.mode()
        ));
    }
}
