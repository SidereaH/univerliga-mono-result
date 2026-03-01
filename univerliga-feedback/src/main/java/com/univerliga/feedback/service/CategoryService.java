package com.univerliga.feedback.service;

import com.univerliga.feedback.dto.CategoriesResponse;
import com.univerliga.feedback.dto.CategoryDto;
import com.univerliga.feedback.dto.CreateCategoryRequest;
import com.univerliga.feedback.dto.CreateSubcategoryRequest;
import com.univerliga.feedback.dto.SubcategoryDto;
import com.univerliga.feedback.dto.UpdateSubcategoryRequest;
import com.univerliga.feedback.error.ApiException;
import com.univerliga.feedback.model.Category;
import com.univerliga.feedback.model.Subcategory;
import com.univerliga.feedback.repository.CategoryRepository;
import com.univerliga.feedback.repository.SubcategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final SubcategoryRepository subcategoryRepository;

    public CategoryService(CategoryRepository categoryRepository, SubcategoryRepository subcategoryRepository) {
        this.categoryRepository = categoryRepository;
        this.subcategoryRepository = subcategoryRepository;
    }

    @Transactional(readOnly = true)
    public CategoriesResponse getCategories() {
        List<CategoryDto> items = categoryRepository.findAllByOrderByIdAsc().stream()
                .map(this::toDto)
                .toList();
        return new CategoriesResponse(items);
    }

    @Transactional
    public CategoryDto createCategory(CreateCategoryRequest request) {
        if (categoryRepository.existsById(request.id())) {
            throw new ApiException(HttpStatus.CONFLICT, "CATEGORY_EXISTS", "Category already exists");
        }
        OffsetDateTime now = OffsetDateTime.now();
        Category category = new Category();
        category.setId(request.id());
        category.setName(request.name());
        category.setActive(request.active());
        category.setCreatedAt(now);
        category.setUpdatedAt(now);
        return toDto(categoryRepository.save(category));
    }

    @Transactional
    public SubcategoryDto createSubcategory(String categoryId, CreateSubcategoryRequest request) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CATEGORY_NOT_FOUND", "Category not found"));
        if (subcategoryRepository.existsById(request.id())) {
            throw new ApiException(HttpStatus.CONFLICT, "SUBCATEGORY_EXISTS", "Subcategory already exists");
        }
        OffsetDateTime now = OffsetDateTime.now();
        Subcategory subcategory = new Subcategory();
        subcategory.setId(request.id());
        subcategory.setName(request.name());
        subcategory.setPolarity(request.polarity());
        subcategory.setActive(request.active());
        subcategory.setCategory(category);
        subcategory.setCreatedAt(now);
        subcategory.setUpdatedAt(now);
        return toDto(subcategoryRepository.save(subcategory));
    }

    @Transactional
    public SubcategoryDto updateSubcategory(String subcategoryId, UpdateSubcategoryRequest request) {
        Subcategory subcategory = subcategoryRepository.findById(subcategoryId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "SUBCATEGORY_NOT_FOUND", "Subcategory not found"));

        if (request.name() != null && !request.name().isBlank()) {
            subcategory.setName(request.name());
        }
        if (request.active() != null) {
            subcategory.setActive(request.active());
        }
        subcategory.setUpdatedAt(OffsetDateTime.now());
        return toDto(subcategoryRepository.save(subcategory));
    }

    private CategoryDto toDto(Category c) {
        List<SubcategoryDto> subcategories = c.getSubcategories().stream()
                .sorted(Comparator.comparing(Subcategory::getId))
                .map(this::toDto)
                .toList();
        return new CategoryDto(c.getId(), c.getName(), c.isActive(), subcategories);
    }

    private SubcategoryDto toDto(Subcategory subcategory) {
        return new SubcategoryDto(subcategory.getId(), subcategory.getName(), subcategory.getPolarity(), subcategory.isActive());
    }
}
