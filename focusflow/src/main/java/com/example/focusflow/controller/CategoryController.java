package com.example.focusflow.controller;

import com.example.focusflow.dto.CategoryRequest;
import com.example.focusflow.dto.CategoryResponse;
import com.example.focusflow.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CategoryController {

    private final CategoryService categoryService;

    // GET /api/categories/user/{userId}
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<CategoryResponse>> getAll(@PathVariable Long userId) {
        return ResponseEntity.ok(categoryService.getByUser(userId));
    }

    // POST /api/categories/user/{userId}
    @PostMapping("/user/{userId}")
    public ResponseEntity<CategoryResponse> create(
            @PathVariable Long userId,
            @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(categoryService.create(userId, request));
    }

    // PUT /api/categories/{categoryId}
    @PutMapping("/{categoryId}")
    public ResponseEntity<CategoryResponse> update(
            @PathVariable Long categoryId,
            @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(categoryService.update(categoryId, request));
    }

    // DELETE /api/categories/{categoryId}
    @DeleteMapping("/{categoryId}")
    public ResponseEntity<Void> delete(@PathVariable Long categoryId) {
        categoryService.delete(categoryId);
        return ResponseEntity.noContent().build();
    }
}
