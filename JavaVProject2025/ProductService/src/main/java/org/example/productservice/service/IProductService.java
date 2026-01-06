package org.example.productservice.service;

import java.util.List;

import org.example.productservice.DTO.ProductDTO;

public interface IProductService {

    //  créer un produit
    ProductDTO createProduct(ProductDTO dto);

    //récupérer un produit par id
    ProductDTO getProductById(Long id);

    //  modifier un produit
    ProductDTO updateProduct(Long id, ProductDTO dto);

    //  récupérer tous les produits
    List<ProductDTO> getAllProducts();

    //  supprimer un produit par id
    void deleteProductById(Long id);

    // Rrécupérer les produits d'une catégorie
    List<ProductDTO> getProductsByCategory(Long categoryId);

    //  diminuer le stock
    void decreaseStock(Long productId, Integer quantity);
}
