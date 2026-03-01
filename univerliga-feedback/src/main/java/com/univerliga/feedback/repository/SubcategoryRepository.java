package com.univerliga.feedback.repository;

import com.univerliga.feedback.model.Subcategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubcategoryRepository extends JpaRepository<Subcategory, String> {

    List<Subcategory> findByIdInAndActiveTrue(List<String> ids);
}
