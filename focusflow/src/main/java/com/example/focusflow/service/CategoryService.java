package com.example.focusflow.service;

import com.example.focusflow.dto.CategoryRequest;
import com.example.focusflow.dto.CategoryResponse;
import com.example.focusflow.model.Category;
import com.example.focusflow.model.User;
import com.example.focusflow.repository.CategoryRepository;
import com.example.focusflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public List<CategoryResponse> getByUser(Long userId) {
        return categoryRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public CategoryResponse create(Long userId, CategoryRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        Category category = new Category();
        category.setName(request.getName());
        category.setUser(user);

        return toResponse(categoryRepository.save(category));
    }

    public CategoryResponse update(Long categoryId, CategoryRequest request) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found: " + categoryId));

        category.setName(request.getName());
        return toResponse(categoryRepository.save(category));
    }

    public void delete(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new RuntimeException("Category not found: " + categoryId);
        }
        categoryRepository.deleteById(categoryId);
    }

    private CategoryResponse toResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .userId(category.getUser() != null ? category.getUser().getId() : null)
                .taskCount(category.getTasks() != null ? category.getTasks().size() : 0)
                .build();
    }
}
