package org.example.productservice.service.imp;

import java.util.ArrayList;
import java.util.List;

import org.example.productservice.DAO.ICategoryDAO;
import org.example.productservice.DAO.IProductDAO;
import org.example.productservice.DTO.ProductDTO;
import org.example.productservice.entity.Category;
import org.example.productservice.entity.Product;
import org.example.productservice.service.IProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional// si qlq chose echoue  la bd annule (rollback)
public class ProductService implements IProductService {

    private final IProductDAO productDAO;
    private final ICategoryDAO categoryDAO;

    public ProductService(IProductDAO productDAO, ICategoryDAO categoryDAO) {
        this.productDAO = productDAO;
        this.categoryDAO = categoryDAO;// il passe par les DAO pour acceder aux donnes
    }

    @Override
    public ProductDTO createProduct(ProductDTO dto) {
        Product product = mapToEntity(dto);
        Product saved = productDAO.save(product);
        return mapToDTO(saved);
    }

    @Override // recupere un produit par son id
    public ProductDTO getProductById(Long id) {
        Product product = productDAO.findById(id);
        return mapToDTO(product);
    }

    @Override //je récupère le produit je met à jour seulement les champs envoyés dans le DTO et je sauvgarde
    public ProductDTO updateProduct(Long id, ProductDTO dto) {
        Product existing = productDAO.findById(id);

        if (dto.getName() != null) existing.setName(dto.getName());
        if (dto.getDescription() != null) existing.setDescription(dto.getDescription());
        if (dto.getPrice() != null) existing.setPrice(dto.getPrice());
        if (dto.getStockQuantity() != null) existing.setStockQuantity(dto.getStockQuantity());

        if (dto.getCategoryId() != null) {
            Category category = categoryDAO.findById(dto.getCategoryId());
            existing.setCategory(category);
        }

        Product updated = productDAO.save(existing);
        return mapToDTO(updated);
    }

    @Override
    public List<ProductDTO> getAllProducts() {
        List<Product> products = productDAO.findAll();
        List<ProductDTO> result = new ArrayList<>();

        for (Product product : products) {
            result.add(mapToDTO(product));
        }

        return result;
    }

    @Override
    public void deleteProductById(Long id) {
        Product product = productDAO.findById(id);
        productDAO.delete(product);
    }

    @Override
    public List<ProductDTO> getProductsByCategory(Long categoryId) {
        List<Product> products = productDAO.findAll();
        List<ProductDTO> result = new ArrayList<>();

        for (Product p : products) {
            if (p.getCategory() != null && p.getCategory().getId().equals(categoryId)) {
                result.add(mapToDTO(p));
            }
        }

        return result;
    }

    @Override
    public void decreaseStock(Long productId, Integer quantity) {
        Product product = productDAO.findById(productId);

        if (product.getStockQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock for product " + productId);
        }

        product.setStockQuantity(product.getStockQuantity() - quantity);
        productDAO.save(product);
    }

     // méthode pour transformer ENTITÉ -> DTO
    private ProductDTO mapToDTO(Product product) {
        ProductDTO dto = new ProductDTO();

        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setStockQuantity(product.getStockQuantity());

        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getId());
        }

        return dto;
    }
     // méthode pour transformer DTO -> entite
    private Product mapToEntity(ProductDTO dto) {
        Product product = new Product();

        product.setId(dto.getId());
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStockQuantity(dto.getStockQuantity());

        if (dto.getCategoryId() != null) {
            Category category = categoryDAO.findById(dto.getCategoryId());
            product.setCategory(category);
        }

        return product;
    }
}
