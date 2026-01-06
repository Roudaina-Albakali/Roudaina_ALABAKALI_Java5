package org.example.productservice;
import java.math.BigDecimal;
import org.example.productservice.DAO.ICategoryDAO;
import org.example.productservice.DAO.IProductDAO;
import org.example.productservice.DTO.ProductDTO;
import org.example.productservice.entity.Category;
import org.example.productservice.entity.Product;
import org.example.productservice.service.imp.ProductService;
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
public class ProductServiceTest {

    @Mock
    private IProductDAO productDAO;

    @Mock
    private ICategoryDAO categoryDAO;

    @InjectMocks
    private ProductService productService;

    private Category category;
    private Product product;
    private ProductDTO productDTO;

    @BeforeEach
    void setUp() {
        // Category for the product
        category = new Category();
        category.setId(1L);
        category.setName("IT");
        category.setDescription("PC category");

        // Product entity
        product = Product.builder()
                .id(1L)
                .name("Laptop")
                .description("A good laptop for the course")
                .price(new BigDecimal("999.99"))
                .stockQuantity(10)
                .category(category)
                .build();

        // Product DTO
        productDTO = ProductDTO.builder()
                .id(1L)
                .name("Laptop")
                .description("A good laptop for the course")
                .price(new BigDecimal("999.99"))
                .stockQuantity(10)
                .categoryId(1L)
                .build();
    }

    // je vérifie :
//que le DTO retourné n’est pas nul
//que l’id et le nom sont corrects
//que les DAO sont bien appelés une seule fois.
    @Test
    void testCreateProduct() {
        when(categoryDAO.findById(1L)).thenReturn(category);
        when(productDAO.save(any(Product.class))).thenReturn(product);

        ProductDTO created = productService.createProduct(productDTO);

        assertNotNull(created);
        assertEquals(product.getId(), created.getId());
        assertEquals("Laptop", created.getName());

        verify(categoryDAO, times(1)).findById(1L);
        verify(productDAO, times(1)).save(any(Product.class));
    }

    // Je vérifie que le service récupère bien un produit par id et le transforme en DTO
    @Test
    void testGetProductById() {
        when(productDAO.findById(1L)).thenReturn(product);

        ProductDTO found = productService.getProductById(1L);

        assertNotNull(found);
        assertEquals(1L, found.getId());
        assertEquals("Laptop", found.getName());

        verify(productDAO, times(1)).findById(1L);
    }

    // UPDATE : test update product
    @Test
    void testUpdateProduct() {
        when(productDAO.findById(1L)).thenReturn(product);
        when(categoryDAO.findById(1L)).thenReturn(category);
        when(productDAO.save(any(Product.class))).thenReturn(product);

        ProductDTO updateDTO = ProductDTO.builder()
                .name("Gaming Laptop")
                .description("Updated laptop")
                .price(new BigDecimal("1299.99"))
                .stockQuantity(5)
                .categoryId(1L)
                .build();

        ProductDTO updated = productService.updateProduct(1L, updateDTO);

        assertNotNull(updated);
        assertEquals("Gaming Laptop", updated.getName());
        assertEquals(new BigDecimal("1299.99"), updated.getPrice());
        assertEquals(5, updated.getStockQuantity());

        verify(productDAO, times(1)).findById(1L);
        verify(productDAO, times(1)).save(any(Product.class));
    }

    // DELETE : test delete by id
    @Test
    void testDeleteProductById() {
        when(productDAO.findById(1L)).thenReturn(product);
        doNothing().when(productDAO).delete(product);

        productService.deleteProductById(1L);

        verify(productDAO, times(1)).findById(1L);
        verify(productDAO, times(1)).delete(product);
    }

    // LOGIC : test decreaseStock
    @Test
    void testDecreaseStock() {
        product.setStockQuantity(10);
        when(productDAO.findById(1L)).thenReturn(product);
        when(productDAO.save(product)).thenReturn(product);

        productService.decreaseStock(1L, 3);

        assertEquals(7, product.getStockQuantity());
        verify(productDAO, times(1)).findById(1L);
        verify(productDAO, times(1)).save(product);
    }
}
