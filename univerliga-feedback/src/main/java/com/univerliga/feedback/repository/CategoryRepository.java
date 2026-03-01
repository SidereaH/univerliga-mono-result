package com.univerliga.feedback.repository;

import com.univerliga.feedback.model.Category;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, String> {

    @EntityGraph(attributePaths = "subcategories")
    List<Category> findAllByOrderByIdAsc();
}
