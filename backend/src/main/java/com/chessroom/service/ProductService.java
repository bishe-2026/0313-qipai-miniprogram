package com.chessroom.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chessroom.dto.ProductDTO;
import com.chessroom.dto.ProductStockAdjustDTO;
import com.chessroom.entity.Product;
import com.chessroom.entity.ProductStockLog;

import java.util.List;

public interface ProductService {

    Page<Product> getProductList(Integer page, Integer size, String keyword, Integer status, String category);

    List<Product> getPublicProducts(String keyword, String category);

    Product getProductById(Long id);

    void createProduct(ProductDTO dto);

    void updateProduct(Long id, ProductDTO dto);

    void updateProductStatus(Long id, Integer status);

    void adjustStock(Long id, ProductStockAdjustDTO dto);

    List<ProductStockLog> getStockLogs(Long productId);
}
