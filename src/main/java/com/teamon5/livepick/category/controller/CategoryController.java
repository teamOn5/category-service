package com.teamon5.livepick.category.controller;

import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.category.dto.response.CategoryResponse;
import com.teamon5.livepick.category.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> findActive() {
        return ApiResponses.ok(categoryService.findActive());
    }

    @GetMapping("/{categoryUuid}")
    public ResponseEntity<ApiResponse<CategoryResponse>> findActiveByUuid(@PathVariable String categoryUuid) {
        return ApiResponses.ok(categoryService.findActiveByUuid(categoryUuid));
    }
}
