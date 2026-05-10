package com.forumfrontier.service;

import com.forumfrontier.model.Category;
import com.forumfrontier.repository.CategoryRepository;
import com.forumfrontier.repository.ThreadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    @Autowired private CategoryRepository categoryRepository;
    @Autowired private ThreadRepository threadRepository;

    public List<Category> getAllActiveCategories() {
        return categoryRepository.findByActiveOrderByDisplayOrderAsc(true);
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    @Transactional
    public Category createCategory(Category category) {
        return categoryRepository.save(category);
    }

    @Transactional
    public Category updateCategory(Long id, Category updated) {
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Category not found"));
        category.setName(updated.getName());
        category.setDescription(updated.getDescription());
        category.setIconClass(updated.getIconClass());
        category.setColorCode(updated.getColorCode());
        category.setDisplayOrder(updated.getDisplayOrder());
        return categoryRepository.save(category);
    }

    @Transactional
    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }

    public long getThreadCountForCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId).orElse(null);
        return category != null ? threadRepository.countByCategory(category) : 0;
    }
}
