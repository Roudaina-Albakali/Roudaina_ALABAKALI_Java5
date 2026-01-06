package org.example.productservice;

import java.util.List;

import org.example.productservice.entity.Category;
import org.example.productservice.repository.CategoryRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
public class CategoryRepositoryTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void testSaveCategory() {
        Category cat = Category.builder()
                .name("IT")
                .description("All IT equipment")
                .build();

        Category saved = categoryRepository.save(cat);

        Assertions.assertNotNull(saved.getId());
        Assertions.assertEquals("IT", saved.getName());
    }

    @Test
    void testFindById() {
        Category cat = categoryRepository.save(
                Category.builder().name("Home").description("Home items").build()
        );

        Category found = categoryRepository.findById(cat.getId()).orElse(null);

        Assertions.assertNotNull(found);
        Assertions.assertEquals("Home", found.getName());
    }

    @Test
    void testFindAll() {
        categoryRepository.save(Category.builder().name("A").build());
        categoryRepository.save(Category.builder().name("B").build());

        List<Category> list = categoryRepository.findAll();

        Assertions.assertEquals(2, list.size());
    }

    @Test
    void testDelete() {
        Category cat = categoryRepository.save(Category.builder().name("Delete").build());

        categoryRepository.deleteById(cat.getId());

        Assertions.assertTrue(categoryRepository.findById(cat.getId()).isEmpty());
    }
}
