package org.example.productservice.DAO;

import java.util.List;

import org.example.productservice.entity.Product;

public interface IProductDAO {
    Product findById(Long id);
    Product save(Product product);
    List<Product> findAll();
    void delete(Product product);
}
