package org.example.productservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.productservice.DTO.CategoryDTO;
import org.example.productservice.controller.CategoryController;
import org.example.productservice.service.imp.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class)
public class CategoryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CategoryService categoryService;

    @Autowired
    private ObjectMapper objectMapper;

    private CategoryDTO categoryDTO;
    private List<CategoryDTO> categoryDTOList;

    @BeforeEach
    void setUp() {
        // One category
        categoryDTO = CategoryDTO.builder()
                .id(1L)
                .name("IT")
                .description("All IT equipment")
                .build();

        // List pour les catg
        categoryDTOList = Arrays.asList(
                categoryDTO,
                CategoryDTO.builder()
                        .id(2L)
                        .name("Multimedia")
                        .description("TV, audio, etc.")
                        .build()
        );
    }

    // CREATE : create a category
    @Test
    void testCreateCategory() throws Exception {
        when(categoryService.createCategory(any(CategoryDTO.class))).thenReturn(categoryDTO);

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoryDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("IT"));

        verify(categoryService, times(1)).createCategory(any(CategoryDTO.class));
    }

    // READ : get a category by id
    @Test
    void testGetCategoryById() throws Exception {
        when(categoryService.getCategoryById(1L)).thenReturn(categoryDTO);

        mockMvc.perform(get("/api/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("IT"));

        verify(categoryService, times(1)).getCategoryById(1L);
    }

    // Recuperer tous les catg  
    @Test
    void testGetAllCategories() throws Exception {
        when(categoryService.getAllCategories()).thenReturn(categoryDTOList);

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("IT"))
                .andExpect(jsonPath("$[1].name").value("Multimedia"));

        verify(categoryService, times(1)).getAllCategories();
    }

    // UPDATE : update a category
    @Test
    void testUpdateCategory() throws Exception {
        CategoryDTO updated = CategoryDTO.builder()
                .id(1L)
                .name("IT & Multimedia")
                .description("IT equipment + multimedia")
                .build();

        when(categoryService.updateCategory(eq(1L), any(CategoryDTO.class))).thenReturn(updated);

        mockMvc.perform(put("/api/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("IT & Multimedia"));

        verify(categoryService, times(1)).updateCategory(eq(1L), any(CategoryDTO.class));
    }

    // DELETE : delete a category
    @Test
    void testDeleteCategory() throws Exception {
        doNothing().when(categoryService).deleteCategory(1L);

        mockMvc.perform(delete("/api/categories/1"))
                .andExpect(status().isNoContent());

        verify(categoryService, times(1)).deleteCategory(1L);
    }
}
