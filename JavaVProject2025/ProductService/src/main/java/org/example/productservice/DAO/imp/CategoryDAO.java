package org.example.productservice.DAO.imp;

import java.util.List;

import org.example.productservice.DAO.ICategoryDAO;
import org.example.productservice.entity.Category;
import org.example.productservice.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CategoryDAO implements ICategoryDAO {

    private final CategoryRepository categoryRepository;

    @Autowired
    public CategoryDAO(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public Category findById(Long id) {// cherche une categ dans bd si y'a pas  lance une errur
        return categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category with id " + id + " not found"));
    }

    @Override
    public Category save(Category category) {//enregister/ 
        return categoryRepository.save(category);
    }

    @Override
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    @Override
    public void delete(Category category) {
        categoryRepository.delete(category);
    }
}
