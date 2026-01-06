package org.example.productservice.service;

import java.util.List;

import org.example.productservice.DTO.CategoryDTO;

public interface ICategoryService {

    CategoryDTO createCategory(CategoryDTO dto);

    // recuperer une categ avec son id
    CategoryDTO getCategoryById(Long id);

    // modifier 
    CategoryDTO updateCategory(Long id, CategoryDTO dto);

    // recup tous les cat
    List<CategoryDTO> getAllCategories();

    void deleteCategory(Long id);
}
