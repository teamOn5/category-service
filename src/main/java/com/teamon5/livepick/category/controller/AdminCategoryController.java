package com.teamon5.livepick.category.controller;

import com.msa.common.core.error.ErrorCodeValidator;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.category.dto.request.CategoryCreateRequest;
import com.teamon5.livepick.category.dto.request.CategoryStatusRequest;
import com.teamon5.livepick.category.dto.request.CategoryUpdateRequest;
import com.teamon5.livepick.category.dto.response.CategoryResponse;
import com.teamon5.livepick.category.entity.CategoryStatus;
import com.teamon5.livepick.category.error.CategoryErrorCode;
import com.teamon5.livepick.category.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

    static {
        ErrorCodeValidator.validate(CategoryErrorCode.values());
    }

    private final CategoryService categoryService;

    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> create(
            @Valid @RequestBody CategoryCreateRequest request
    ) {
        return ApiResponses.created(categoryService.create(request));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> findAll(
            @RequestParam(required = false) CategoryStatus status
    ) {
        return ApiResponses.ok(categoryService.findAll(status));
    }

    @GetMapping("/{categoryUuid}")
    public ResponseEntity<ApiResponse<CategoryResponse>> findByUuid(@PathVariable String categoryUuid) {
        return ApiResponses.ok(categoryService.findByUuid(categoryUuid));
    }

    @PutMapping("/{categoryUuid}")
    public ResponseEntity<ApiResponse<CategoryResponse>> update(
            @PathVariable String categoryUuid,
            @Valid @RequestBody CategoryUpdateRequest request
    ) {
        return ApiResponses.ok(categoryService.update(categoryUuid, request));
    }

    @PatchMapping("/{categoryUuid}/status")
    public ResponseEntity<ApiResponse<CategoryResponse>> changeStatus(
            @PathVariable String categoryUuid,
            @Valid @RequestBody CategoryStatusRequest request
    ) {
        return ApiResponses.ok(categoryService.changeStatus(categoryUuid, request));
    }

    @DeleteMapping("/{categoryUuid}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String categoryUuid) {
        categoryService.delete(categoryUuid);
        return ApiResponses.ok();
    }
}
