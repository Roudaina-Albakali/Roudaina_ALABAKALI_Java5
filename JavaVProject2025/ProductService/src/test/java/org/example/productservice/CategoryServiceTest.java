package org.example.productservice;

import java.util.Arrays;
import java.util.List;

import org.example.productservice.DAO.ICategoryDAO;
import org.example.productservice.DTO.CategoryDTO;
import org.example.productservice.entity.Category;
import org.example.productservice.service.imp.CategoryService;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class CategoryServiceTest {

    @Mock
    private ICategoryDAO categoryDAO;

    @InjectMocks
    private CategoryService categoryService;

    private Category category;
    private CategoryDTO categoryDTO;

    @BeforeEach
    void setUp() {
        // Category entity
        category = Category.builder()
                .id(1L)
                .name("IT")
                .description("All IT equipment")
                .build();

        // Category DTO
        categoryDTO = CategoryDTO.builder()
                .id(1L)
                .name("IT")
                .description("All IT equipment")
                .build();
    }

    // CREATE : test create category
    @Test
    void testCreateCategory() {
        when(categoryDAO.save(any(Category.class))).thenReturn(category);

        CategoryDTO created = categoryService.createCategory(categoryDTO);

        assertNotNull(created);
        assertEquals(category.getId(), created.getId());
        assertEquals("IT", created.getName());

        verify(categoryDAO, times(1)).save(any(Category.class));
    }

    // READ : find by id
    @Test
    void testGetCategoryById() {
        when(categoryDAO.findById(1L)).thenReturn(category);

        CategoryDTO found = categoryService.getCategoryById(1L);

        assertNotNull(found);
        assertEquals(1L, found.getId());
        assertEquals("IT", found.getName());

        verify(categoryDAO, times(1)).findById(1L);
    }

    // READ ALL
    @Test
    void testGetAllCategories() {
        when(categoryDAO.findAll()).thenReturn(Arrays.asList(category));

        List<CategoryDTO> list = categoryService.getAllCategories();

        assertNotNull(list);
        assertEquals(1, list.size());
        assertEquals("IT", list.get(0).getName());

        verify(categoryDAO, times(1)).findAll();
    }

    // UPDATE
    @Test
    void testUpdateCategory() {
        when(categoryDAO.findById(1L)).thenReturn(category);
        when(categoryDAO.save(any(Category.class))).thenReturn(category);

        CategoryDTO updateDTO = CategoryDTO.builder()
                .name("IT & Multimedia")
                .description("IT + Multimedia equipment")
                .build();

        CategoryDTO updated = categoryService.updateCategory(1L, updateDTO);

        assertNotNull(updated);
        assertEquals("IT & Multimedia", updated.getName());
        assertEquals("IT + Multimedia equipment", updated.getDescription());

        verify(categoryDAO, times(1)).findById(1L);
        verify(categoryDAO, times(1)).save(any(Category.class));
    }

    // DELETE
    @Test
    void testDeleteCategory() {
        when(categoryDAO.findById(1L)).thenReturn(category);
        doNothing().when(categoryDAO).delete(category);

        categoryService.deleteCategory(1L);

        verify(categoryDAO, times(1)).findById(1L);
        verify(categoryDAO, times(1)).delete(category);
    }
}
