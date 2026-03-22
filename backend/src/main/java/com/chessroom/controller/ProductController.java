package com.chessroom.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chessroom.dto.PageResult;
import com.chessroom.dto.ProductDTO;
import com.chessroom.dto.ProductStockAdjustDTO;
import com.chessroom.dto.Result;
import com.chessroom.entity.Product;
import com.chessroom.entity.ProductStockLog;
import com.chessroom.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public Result<PageResult<Product>> getProductList(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String category) {
        if (!isAdmin(request)) {
            return Result.forbidden("仅管理员可访问商品管理");
        }
        Page<Product> result = productService.getProductList(page, size, keyword, status, category);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize()));
    }

    @GetMapping("/public/list")
    public Result<List<Product>> getPublicProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {
        return Result.success(productService.getPublicProducts(keyword, category));
    }

    @GetMapping("/public/{id}")
    public Result<Product> getPublicProduct(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        if (product == null || product.getStatus() == null || product.getStatus() != 1) {
            return Result.error("商品不存在或已下架");
        }
        return Result.success(product);
    }

    @PostMapping
    public Result<Void> createProduct(HttpServletRequest request, @Valid @RequestBody ProductDTO dto) {
        if (!isAdmin(request)) {
            return Result.forbidden("仅管理员可创建商品");
        }
        try {
            productService.createProduct(dto);
            return Result.successMessage("商品创建成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Void> updateProduct(HttpServletRequest request, @PathVariable Long id, @Valid @RequestBody ProductDTO dto) {
        if (!isAdmin(request)) {
            return Result.forbidden("仅管理员可更新商品");
        }
        try {
            productService.updateProduct(id, dto);
            return Result.successMessage("商品更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateProductStatus(HttpServletRequest request, @PathVariable Long id, @RequestParam Integer status) {
        if (!isAdmin(request)) {
            return Result.forbidden("仅管理员可更新商品状态");
        }
        try {
            productService.updateProductStatus(id, status);
            return Result.successMessage("商品状态更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/stock")
    public Result<Void> adjustStock(HttpServletRequest request, @PathVariable Long id, @Valid @RequestBody ProductStockAdjustDTO dto) {
        if (!isAdmin(request)) {
            return Result.forbidden("仅管理员可调整库存");
        }
        try {
            productService.adjustStock(id, dto);
            return Result.successMessage("库存调整成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}/stock-logs")
    public Result<List<ProductStockLog>> getStockLogs(HttpServletRequest request, @PathVariable Long id) {
        if (!isAdmin(request)) {
            return Result.forbidden("仅管理员可查看库存流水");
        }
        return Result.success(productService.getStockLogs(id));
    }

    private boolean isAdmin(HttpServletRequest request) {
        return "admin".equals(request.getAttribute("userType"));
    }
}
