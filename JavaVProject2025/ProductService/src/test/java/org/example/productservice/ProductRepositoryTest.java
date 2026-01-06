package org.example.productservice;

import java.math.BigDecimal;
import java.util.List;

import org.example.productservice.entity.Category;
import org.example.productservice.entity.Product;
import org.example.productservice.repository.CategoryRepository;
import org.example.productservice.repository.ProductRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
public class ProductRepositoryTest {// verifier que productrepository fonctionne correctemnt

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;// elle crer une catg

    private Product createProduct() {
        Category category = categoryRepository.save(
                Category.builder()
                        .name("IT")
                        .description("IT equipment")
                        .build()
        );

        return Product.builder()
                .name("Laptop")
                .description("Powerful laptop")
                .price(new BigDecimal("999.99"))
                .stockQuantity(5)
                .category(category)
                .build();
    }

    @Test
    void testSaveProduct() {
        Product p = createProduct();

        Product saved = productRepository.save(p);

        Assertions.assertNotNull(saved.getId());
        Assertions.assertEquals("Laptop", saved.getName());
        Assertions.assertEquals(5, saved.getStockQuantity());
    }

    @Test
    void testFindById() {
        Product saved = productRepository.save(createProduct());

        Product found = productRepository.findById(saved.getId()).orElse(null);

        Assertions.assertNotNull(found);
        Assertions.assertEquals(saved.getName(), found.getName());
    }

    @Test
    void testFindAll() {
        productRepository.save(createProduct());
        productRepository.save(createProduct());

        List<Product> list = productRepository.findAll();

        Assertions.assertEquals(2, list.size());
    }

    @Test
    void testDelete() {
        Product saved = productRepository.save(createProduct());

        productRepository.deleteById(saved.getId());

        Assertions.assertTrue(productRepository.findById(saved.getId()).isEmpty());
    }
}
