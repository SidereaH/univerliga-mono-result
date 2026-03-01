package com.univerliga.feedback.controller;

import com.univerliga.feedback.dto.ApiResponse;
import com.univerliga.feedback.dto.CategoriesResponse;
import com.univerliga.feedback.dto.CategoryDto;
import com.univerliga.feedback.dto.CreateCategoryRequest;
import com.univerliga.feedback.dto.CreateReviewRequest;
import com.univerliga.feedback.dto.CreateSubcategoryRequest;
import com.univerliga.feedback.dto.DeleteResponse;
import com.univerliga.feedback.dto.RawReviewListResponse;
import com.univerliga.feedback.dto.ReviewListResponse;
import com.univerliga.feedback.dto.ReviewResponse;
import com.univerliga.feedback.dto.SubcategoryDto;
import com.univerliga.feedback.dto.UpdateReviewRequest;
import com.univerliga.feedback.dto.UpdateSubcategoryRequest;
import com.univerliga.feedback.model.ContextType;
import com.univerliga.feedback.service.CategoryService;
import com.univerliga.feedback.service.ReviewService;
import com.univerliga.feedback.util.ApiResponseFactory;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/feedback")
public class FeedbackController {

    private final CategoryService categoryService;
    private final ReviewService reviewService;
    private final ApiResponseFactory responseFactory;

    public FeedbackController(CategoryService categoryService,
                              ReviewService reviewService,
                              ApiResponseFactory responseFactory) {
        this.categoryService = categoryService;
        this.reviewService = reviewService;
        this.responseFactory = responseFactory;
    }

    @Operation(summary = "List categories")
    @GetMapping("/categories")
    public ApiResponse<CategoriesResponse> categories() {
        return responseFactory.success(categoryService.getCategories());
    }

    @Operation(summary = "Create category")
    @PreAuthorize("hasAnyAuthority('ROLE_HR','ROLE_ADMIN')")
    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CategoryDto> createCategory(@Valid @RequestBody CreateCategoryRequest request) {
        return responseFactory.success(categoryService.createCategory(request));
    }

    @Operation(summary = "Create subcategory")
    @PreAuthorize("hasAnyAuthority('ROLE_HR','ROLE_ADMIN')")
    @PostMapping("/categories/{categoryId}/subcategories")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<SubcategoryDto> createSubcategory(@PathVariable String categoryId,
                                                          @Valid @RequestBody CreateSubcategoryRequest request) {
        return responseFactory.success(categoryService.createSubcategory(categoryId, request));
    }

    @Operation(summary = "Update subcategory")
    @PreAuthorize("hasAnyAuthority('ROLE_HR','ROLE_ADMIN')")
    @PatchMapping("/subcategories/{subcategoryId}")
    public ApiResponse<SubcategoryDto> updateSubcategory(@PathVariable String subcategoryId,
                                                          @RequestBody UpdateSubcategoryRequest request) {
        return responseFactory.success(categoryService.updateSubcategory(subcategoryId, request));
    }

    @Operation(summary = "Create review")
    @PreAuthorize("hasAnyAuthority('ROLE_EMPLOYEE','ROLE_MANAGER','ROLE_HR','ROLE_ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ReviewResponse> create(@Valid @RequestBody CreateReviewRequest request) {
        return responseFactory.success(reviewService.create(request));
    }

    @Operation(summary = "Update review")
    @PreAuthorize("hasAnyAuthority('ROLE_EMPLOYEE','ROLE_MANAGER','ROLE_HR','ROLE_ADMIN')")
    @PutMapping("/{reviewId}")
    public ApiResponse<ReviewResponse> update(@PathVariable String reviewId,
                                              @Valid @RequestBody UpdateReviewRequest request) {
        return responseFactory.success(reviewService.update(reviewId, request));
    }

    @Operation(summary = "My reviews")
    @PreAuthorize("hasAnyAuthority('ROLE_EMPLOYEE','ROLE_MANAGER','ROLE_HR','ROLE_ADMIN')")
    @GetMapping("/my")
    public ApiResponse<ReviewListResponse> my(@RequestParam(required = false) ContextType contextType,
                                              @RequestParam(required = false) String contextRef,
                                              @RequestParam(required = false) Integer page,
                                              @RequestParam(required = false) Integer size) {
        return responseFactory.success(reviewService.my(contextType, contextRef, page, size));
    }

    @Operation(summary = "Inbox reviews")
    @PreAuthorize("hasAnyAuthority('ROLE_EMPLOYEE','ROLE_MANAGER','ROLE_HR','ROLE_ADMIN')")
    @GetMapping("/inbox")
    public ApiResponse<ReviewListResponse> inbox(@RequestParam(required = false) ContextType contextType,
                                                  @RequestParam(required = false) String contextRef,
                                                  @RequestParam(required = false) String targetPersonId,
                                                  @RequestParam(required = false) Integer page,
                                                  @RequestParam(required = false) Integer size) {
        return responseFactory.success(reviewService.inbox(contextType, contextRef, targetPersonId, page, size));
    }

    @Operation(summary = "Raw reviews with author info")
    @PreAuthorize("hasAnyAuthority('ROLE_HR','ROLE_ADMIN')")
    @GetMapping("/raw")
    public ApiResponse<RawReviewListResponse> raw(@RequestParam(required = false) ContextType contextType,
                                                   @RequestParam(required = false) String contextRef,
                                                   @RequestParam(required = false) String targetPersonId,
                                                   @RequestParam(required = false) String authorPersonId,
                                                   @RequestParam(required = false) Integer page,
                                                   @RequestParam(required = false) Integer size) {
        return responseFactory.success(reviewService.raw(contextType, contextRef, targetPersonId, authorPersonId, page, size));
    }

    @Operation(summary = "Soft delete review")
    @PreAuthorize("hasAnyAuthority('ROLE_HR','ROLE_ADMIN')")
    @DeleteMapping("/{reviewId}")
    public ApiResponse<DeleteResponse> delete(@PathVariable String reviewId) {
        return responseFactory.success(reviewService.delete(reviewId));
    }
}
