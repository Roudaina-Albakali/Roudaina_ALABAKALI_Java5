package org.example.productservice.DAO;

import java.util.List;

import org.example.productservice.entity.Category;

public interface ICategoryDAO {
    Category findById(Long id);
    Category save(Category category);
    List<Category> findAll();
    void delete(Category category);
}
