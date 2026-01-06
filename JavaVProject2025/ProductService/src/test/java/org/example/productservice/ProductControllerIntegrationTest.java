package org.example.productservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.productservice.DTO.ProductDTO;
import org.example.productservice.controller.ProductController;
import org.example.productservice.service.imp.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
public class ProductControllerIntegrationTest {
        

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    private ProductDTO productDTO;
    private List<ProductDTO> productDTOList;

    @BeforeEach
    void setUp() {
        // Base product
        productDTO = ProductDTO.builder()
                .id(1L)
                .name("Laptop")
                .description("A good laptop for the course")
                .price(new BigDecimal("999.99"))
                .stockQuantity(10)
                .categoryId(1L)
                .build();

        // Product list
        productDTOList = Arrays.asList(
                productDTO,
                ProductDTO.builder()
                        .id(2L)
                        .name("Keyboard")
                        .description("Mechanical keyboard")
                        .price(new BigDecimal("59.99"))
                        .stockQuantity(20)
                        .categoryId(1L)
                        .build()
        );
    }

    // CREATE : create a product
    @Test
    void testCreateProduct() throws Exception {
        when(productService.createProduct(any(ProductDTO.class))).thenReturn(productDTO);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Laptop"));

        verify(productService, times(1)).createProduct(any(ProductDTO.class));
    }

    // READ : get all products
    @Test
    void testGetAllProducts() throws Exception {
        when(productService.getAllProducts()).thenReturn(productDTOList);

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Laptop"))
                .andExpect(jsonPath("$[1].name").value("Keyboard"));

        verify(productService, times(1)).getAllProducts();
    }

    // READ : get product by id
    @Test
    void testGetProductById() throws Exception {
        when(productService.getProductById(1L)).thenReturn(productDTO);

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Laptop"));

        verify(productService, times(1)).getProductById(1L);
    }

    // UPDATE : update product
    @Test
    void testUpdateProduct() throws Exception {
        ProductDTO updatedProduct = ProductDTO.builder()
                .id(1L)
                .name("Gaming Laptop")
                .description("Updated laptop")
                .price(new BigDecimal("1299.99"))
                .stockQuantity(5)
                .categoryId(1L)
                .build();

        when(productService.updateProduct(eq(1L), any(ProductDTO.class))).thenReturn(updatedProduct);

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedProduct)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gaming Laptop"))
                .andExpect(jsonPath("$.price").value(1299.99));

        verify(productService, times(1)).updateProduct(eq(1L), any(ProductDTO.class));
    }

    // DELETE : delete a product
    @Test
    void testDeleteProduct() throws Exception {
        doNothing().when(productService).deleteProductById(1L);

        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isNoContent());

        verify(productService, times(1)).deleteProductById(1L);
    }
}
