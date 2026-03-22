package com.chessroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chessroom.dto.ProductDTO;
import com.chessroom.dto.ProductStockAdjustDTO;
import com.chessroom.entity.Product;
import com.chessroom.entity.ProductStockLog;
import com.chessroom.mapper.ProductMapper;
import com.chessroom.mapper.ProductStockLogMapper;
import com.chessroom.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private ProductStockLogMapper productStockLogMapper;

    @Override
    public Page<Product> getProductList(Integer page, Integer size, String keyword, Integer status, String category) {
        Page<Product> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Product::getName, keyword).or().like(Product::getCategory, keyword));
        }
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(Product::getCategory, category);
        }
        wrapper.orderByDesc(Product::getUpdatedAt).orderByDesc(Product::getCreatedAt);
        return productMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public List<Product> getPublicProducts(String keyword, String category) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Product::getName, keyword).or().like(Product::getCategory, keyword));
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(Product::getCategory, category);
        }
        wrapper.orderByDesc(Product::getUpdatedAt).orderByDesc(Product::getCreatedAt);
        return productMapper.selectList(wrapper);
    }

    @Override
    public Product getProductById(Long id) {
        return productMapper.selectById(id);
    }

    @Override
    public void createProduct(ProductDTO dto) {
        Product product = new Product();
        product.setName(dto.getName());
        product.setCategory(dto.getCategory());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        product.setImage(dto.getImage());
        product.setDescription(dto.getDescription());
        productMapper.insert(product);
    }

    @Override
    public void updateProduct(Long id, ProductDTO dto) {
        Product product = getRequiredProduct(id);
        product.setName(dto.getName());
        product.setCategory(dto.getCategory());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setStatus(dto.getStatus() != null ? dto.getStatus() : product.getStatus());
        product.setImage(dto.getImage());
        product.setDescription(dto.getDescription());
        productMapper.updateById(product);
    }

    @Override
    public void updateProductStatus(Long id, Integer status) {
        Product product = getRequiredProduct(id);
        product.setStatus(status);
        productMapper.updateById(product);
    }

    @Override
    @Transactional
    public void adjustStock(Long id, ProductStockAdjustDTO dto) {
        Product product = getRequiredProduct(id);
        int beforeStock = product.getStock() != null ? product.getStock() : 0;
        int afterStock = beforeStock + dto.getChangeQuantity();
        if (afterStock < 0) {
            throw new RuntimeException("库存不足，无法调整");
        }
        product.setStock(afterStock);
        productMapper.updateById(product);
        recordStockLog(product.getId(), dto.getChangeQuantity() >= 0 ? "manual_in" : "manual_out",
                dto.getChangeQuantity(), beforeStock, afterStock, "product", product.getId(), dto.getRemark());
    }

    @Override
    public List<ProductStockLog> getStockLogs(Long productId) {
        LambdaQueryWrapper<ProductStockLog> wrapper = new LambdaQueryWrapper<>();
        if (productId != null) {
            wrapper.eq(ProductStockLog::getProductId, productId);
        }
        wrapper.orderByDesc(ProductStockLog::getCreatedAt);
        return productStockLogMapper.selectList(wrapper);
    }

    private Product getRequiredProduct(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        return product;
    }

    private void recordStockLog(Long productId, String changeType, Integer changeQuantity, Integer beforeStock,
                                Integer afterStock, String sourceType, Long sourceId, String remark) {
        ProductStockLog log = new ProductStockLog();
        log.setProductId(productId);
        log.setChangeType(changeType);
        log.setChangeQuantity(changeQuantity);
        log.setBeforeStock(beforeStock);
        log.setAfterStock(afterStock);
        log.setSourceType(sourceType);
        log.setSourceId(sourceId);
        log.setRemark(remark);
        productStockLogMapper.insert(log);
    }
}
