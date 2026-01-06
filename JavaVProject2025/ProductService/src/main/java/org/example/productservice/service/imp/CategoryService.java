package org.example.productservice.service.imp;

import java.util.ArrayList;
import java.util.List;

import org.example.productservice.DAO.ICategoryDAO;
import org.example.productservice.DTO.CategoryDTO;
import org.example.productservice.entity.Category;
import org.example.productservice.service.ICategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CategoryService implements ICategoryService {

    private final ICategoryDAO categoryDAO;

    public CategoryService(ICategoryDAO categoryDAO) {
        this.categoryDAO = categoryDAO;
    }

    // creer une nouvelle categ
    @Override
    public CategoryDTO createCategory(CategoryDTO dto) {
        Category category = mapToEntity(dto);
        Category saved = categoryDAO.save(category);
        return mapToDTO(saved);
    }

    // recuperer une cat selon id
    @Override
    public CategoryDTO getCategoryById(Long id) {
        Category category = categoryDAO.findById(id);
        return mapToDTO(category);
    }

    // ici je modifier seulement les champs envoyes
    @Override
    public CategoryDTO updateCategory(Long id, CategoryDTO dto) {
        Category existing = categoryDAO.findById(id);

        if (dto.getName() != null) existing.setName(dto.getName());
        if (dto.getDescription() != null) existing.setDescription(dto.getDescription());

        Category updated = categoryDAO.save(existing);// puis je suavgarde
        return mapToDTO(updated);
    }

    // recupere toutes les cate depuis bd
    @Override
    public List<CategoryDTO> getAllCategories() {
        List<Category> categories = categoryDAO.findAll();
        List<CategoryDTO> result = new ArrayList<>();

        for (Category c : categories) {
            result.add(mapToDTO(c));
        }

        return result;
    }

    // DELETE
    @Override
    public void deleteCategory(Long id) {
        Category category = categoryDAO.findById(id);
        categoryDAO.delete(category);
    }

    // ------------------- MAPPERS -------------------
   
    private CategoryDTO mapToDTO(Category category) {
        CategoryDTO dto = new CategoryDTO();

        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());

        return dto;
    }
    
    private Category mapToEntity(CategoryDTO dto) {
        Category category = new Category();

        category.setId(dto.getId());
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());

        return category;
    }
}
