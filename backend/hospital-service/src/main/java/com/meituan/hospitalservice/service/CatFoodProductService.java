package com.meituan.hospitalservice.service;

import com.meituan.hospitalservice.entity.CatFoodProduct;
import com.meituan.hospitalservice.repository.CatFoodProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CatFoodProductService {

    private final CatFoodProductRepository productRepository;

    /**
     * 添加新产品
     */
    public CatFoodProduct addProduct(String name, String description, CatFoodProduct.ProductType type,
                                    CatFoodProduct.AgeGroup ageGroup, CatFoodProduct.HealthCondition healthCondition,
                                    java.math.BigDecimal price, Integer stockQuantity, Integer minStockLevel,
                                    String brand, String manufacturer, String ingredients, String nutritionInfo,
                                    String imageUrl, Long createdBy, String stationId) {
        
        log.info("添加新产品: name={}, type={}", name, type);
        
        CatFoodProduct product = new CatFoodProduct();
        product.setProductCode(generateProductCode());
        product.setName(name);
        product.setDescription(description);
        product.setType(type);
        product.setAgeGroup(ageGroup);
        product.setHealthCondition(healthCondition);
        product.setPrice(price);
        product.setStockQuantity(stockQuantity);
        product.setMinStockLevel(minStockLevel);
        product.setBrand(brand);
        product.setManufacturer(manufacturer);
        product.setIngredients(ingredients);
        product.setNutritionInfo(nutritionInfo);
        product.setImageUrl(imageUrl);
        product.setQrCode(generateQRCode(product.getProductCode()));
        product.setCreatedBy(createdBy);
        product.setStationId(stationId);

        return productRepository.save(product);
    }

    /**
     * 更新产品信息
     */
    public CatFoodProduct updateProduct(Long productId, String name, String description,
                                       java.math.BigDecimal price, Integer stockQuantity,
                                       String ingredients, String nutritionInfo) {
        
        CatFoodProduct product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("产品不存在"));

        if (name != null) product.setName(name);
        if (description != null) product.setDescription(description);
        if (price != null) product.setPrice(price);
        if (stockQuantity != null) product.setStockQuantity(stockQuantity);
        if (ingredients != null) product.setIngredients(ingredients);
        if (nutritionInfo != null) product.setNutritionInfo(nutritionInfo);

        return productRepository.save(product);
    }

    /**
     * 根据ID获取产品
     */
    @Transactional(readOnly = true)
    public Optional<CatFoodProduct> getProductById(Long productId) {
        return productRepository.findById(productId);
    }

    /**
     * 根据编码获取产品
     */
    @Transactional(readOnly = true)
    public Optional<CatFoodProduct> getProductByCode(String productCode) {
        return productRepository.findByProductCode(productCode);
    }

    /**
     * 获取站点产品列表
     */
    @Transactional(readOnly = true)
    public List<CatFoodProduct> getStationProducts(String stationId) {
        return productRepository.findByStationIdAndStatusOrderByCreatedAtDesc(stationId, CatFoodProduct.ProductStatus.ACTIVE);
    }

    /**
     * 分页获取站点产品
     */
    @Transactional(readOnly = true)
    public Page<CatFoodProduct> getStationProducts(String stationId, Pageable pageable) {
        return productRepository.findByStationIdAndStatusOrderByCreatedAtDesc(stationId, CatFoodProduct.ProductStatus.ACTIVE, pageable);
    }

    /**
     * 更新库存
     */
    public void updateStock(Long productId, Integer newQuantity) {
        log.info("更新产品库存: productId={}, newQuantity={}", productId, newQuantity);
        if (newQuantity < 0) {
            throw new RuntimeException("库存数量不能为负数");
        }
        productRepository.updateStock(productId, newQuantity);
    }

    /**
     * 减少库存（用于销售）
     */
    public boolean decreaseStock(Long productId, Integer quantity) {
        CatFoodProduct product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("产品不存在"));

        if (product.getStockQuantity() < quantity) {
            throw new RuntimeException("库存不足");
        }

        product.setStockQuantity(product.getStockQuantity() - quantity);
        
        // 自动更新状态
        if (product.getStockQuantity() == 0) {
            product.setStatus(CatFoodProduct.ProductStatus.OUT_OF_STOCK);
        }

        productRepository.save(product);
        return true;
    }

    /**
     * 获取低库存产品
     */
    @Transactional(readOnly = true)
    public List<CatFoodProduct> getLowStockProducts() {
        return productRepository.findLowStockProducts();
    }

    /**
     * 根据条件搜索产品
     */
    @Transactional(readOnly = true)
    public List<CatFoodProduct> searchProducts(CatFoodProduct.ProductType type,
                                              CatFoodProduct.AgeGroup ageGroup,
                                              CatFoodProduct.HealthCondition healthCondition) {
        return productRepository.findProductsByCriteria(type, ageGroup, healthCondition);
    }

    /**
     * 更新产品状态
     */
    public CatFoodProduct updateProductStatus(Long productId, CatFoodProduct.ProductStatus status) {
        CatFoodProduct product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("产品不存在"));
        
        product.setStatus(status);
        return productRepository.save(product);
    }

    /**
     * 生成产品编码
     */
    private String generateProductCode() {
        return "CATFOOD" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * 生成二维码信息
     */
    private String generateQRCode(String productCode) {
        return "CATFOOD_QR_" + productCode;
    }
}