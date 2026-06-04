package com.meituan.hospitalservice.controller;

import com.meituan.hospitalservice.entity.CatFoodProduct;
import com.meituan.hospitalservice.service.CatFoodProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/hospital/products")
@RequiredArgsConstructor
@Slf4j
public class CatFoodProductController {

    private final CatFoodProductService productService;

    /**
     * 添加新产品
     */
    @PostMapping("/add")
    public ResponseEntity<?> addProduct(@Valid @RequestBody AddProductRequest request) {
        try {
            CatFoodProduct product = productService.addProduct(
                    request.getName(),
                    request.getDescription(),
                    CatFoodProduct.ProductType.valueOf(request.getType()),
                    CatFoodProduct.AgeGroup.valueOf(request.getAgeGroup()),
                    CatFoodProduct.HealthCondition.valueOf(request.getHealthCondition()),
                    request.getPrice(),
                    request.getStockQuantity(),
                    request.getMinStockLevel(),
                    request.getBrand(),
                    request.getManufacturer(),
                    request.getIngredients(),
                    request.getNutritionInfo(),
                    request.getImageUrl(),
                    request.getCreatedBy(),
                    request.getStationId()
            );
            return ResponseEntity.ok(new ApiResponse(true, "产品添加成功", product));
        } catch (Exception e) {
            log.error("添加产品失败", e);
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    /**
     * 更新产品信息
     */
    @PutMapping("/{productId}")
    public ResponseEntity<?> updateProduct(@PathVariable Long productId, 
                                         @Valid @RequestBody UpdateProductRequest request) {
        try {
            CatFoodProduct product = productService.updateProduct(
                    productId,
                    request.getName(),
                    request.getDescription(),
                    request.getPrice(),
                    request.getStockQuantity(),
                    request.getIngredients(),
                    request.getNutritionInfo()
            );
            return ResponseEntity.ok(new ApiResponse(true, "产品更新成功", product));
        } catch (Exception e) {
            log.error("更新产品失败", e);
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    /**
     * 获取产品详情
     */
    @GetMapping("/{productId}")
    public ResponseEntity<?> getProduct(@PathVariable Long productId) {
        try {
            return productService.getProductById(productId)
                    .map(product -> ResponseEntity.ok(new ApiResponse(true, "获取成功", product)))
                    .orElse(ResponseEntity.badRequest().body(new ApiResponse(false, "产品不存在", null)));
        } catch (Exception e) {
            log.error("获取产品详情失败", e);
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "服务器错误", null));
        }
    }

    /**
     * 根据产品编码获取产品
     */
    @GetMapping("/code/{productCode}")
    public ResponseEntity<?> getProductByCode(@PathVariable String productCode) {
        try {
            return productService.getProductByCode(productCode)
                    .map(product -> ResponseEntity.ok(new ApiResponse(true, "获取成功", product)))
                    .orElse(ResponseEntity.badRequest().body(new ApiResponse(false, "产品不存在", null)));
        } catch (Exception e) {
            log.error("获取产品详情失败", e);
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "服务器错误", null));
        }
    }

    /**
     * 获取站点产品列表
     */
    @GetMapping("/station/{stationId}")
    public ResponseEntity<?> getStationProducts(@PathVariable String stationId,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        try {
            Page<CatFoodProduct> products = productService.getStationProducts(
                    stationId, PageRequest.of(page, size));
            return ResponseEntity.ok(new ApiResponse(true, "获取成功", products));
        } catch (Exception e) {
            log.error("获取站点产品失败", e);
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "服务器错误", null));
        }
    }

    /**
     * 更新库存
     */
    @PutMapping("/{productId}/stock")
    public ResponseEntity<?> updateStock(@PathVariable Long productId, 
                                       @RequestParam Integer newQuantity) {
        try {
            productService.updateStock(productId, newQuantity);
            return ResponseEntity.ok(new ApiResponse(true, "库存更新成功", null));
        } catch (Exception e) {
            log.error("更新库存失败", e);
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    /**
     * 减少库存（销售）
     */
    @PutMapping("/{productId}/decrease-stock")
    public ResponseEntity<?> decreaseStock(@PathVariable Long productId, 
                                         @RequestParam Integer quantity) {
        try {
            boolean success = productService.decreaseStock(productId, quantity);
            return ResponseEntity.ok(new ApiResponse(success, "库存减少" + (success ? "成功" : "失败"), null));
        } catch (Exception e) {
            log.error("减少库存失败", e);
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    /**
     * 获取低库存产品
     */
    @GetMapping("/low-stock")
    public ResponseEntity<?> getLowStockProducts() {
        try {
            List<CatFoodProduct> products = productService.getLowStockProducts();
            return ResponseEntity.ok(new ApiResponse(true, "获取成功", products));
        } catch (Exception e) {
            log.error("获取低库存产品失败", e);
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "服务器错误", null));
        }
    }

    /**
     * 搜索产品
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchProducts(@RequestParam(required = false) String type,
                                          @RequestParam(required = false) String ageGroup,
                                          @RequestParam(required = false) String healthCondition) {
        try {
            CatFoodProduct.ProductType productType = type != null ? CatFoodProduct.ProductType.valueOf(type) : null;
            CatFoodProduct.AgeGroup ageGroupEnum = ageGroup != null ? CatFoodProduct.AgeGroup.valueOf(ageGroup) : null;
            CatFoodProduct.HealthCondition healthConditionEnum = healthCondition != null ? CatFoodProduct.HealthCondition.valueOf(healthCondition) : null;

            List<CatFoodProduct> products = productService.searchProducts(productType, ageGroupEnum, healthConditionEnum);
            return ResponseEntity.ok(new ApiResponse(true, "搜索成功", products));
        } catch (Exception e) {
            log.error("搜索产品失败", e);
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    /**
     * 更新产品状态
     */
    @PutMapping("/{productId}/status")
    public ResponseEntity<?> updateProductStatus(@PathVariable Long productId, 
                                                @RequestParam String status) {
        try {
            CatFoodProduct product = productService.updateProductStatus(
                    productId, CatFoodProduct.ProductStatus.valueOf(status));
            return ResponseEntity.ok(new ApiResponse(true, "状态更新成功", product));
        } catch (Exception e) {
            log.error("更新产品状态失败", e);
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    // Request DTOs
    public static class AddProductRequest {
        private String name;
        private String description;
        private String type;
        private String ageGroup;
        private String healthCondition;
        private BigDecimal price;
        private Integer stockQuantity;
        private Integer minStockLevel;
        private String brand;
        private String manufacturer;
        private String ingredients;
        private String nutritionInfo;
        private String imageUrl;
        private Long createdBy;
        private String stationId;
        
        // getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getAgeGroup() { return ageGroup; }
        public void setAgeGroup(String ageGroup) { this.ageGroup = ageGroup; }
        public String getHealthCondition() { return healthCondition; }
        public void setHealthCondition(String healthCondition) { this.healthCondition = healthCondition; }
        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
        public Integer getStockQuantity() { return stockQuantity; }
        public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
        public Integer getMinStockLevel() { return minStockLevel; }
        public void setMinStockLevel(Integer minStockLevel) { this.minStockLevel = minStockLevel; }
        public String getBrand() { return brand; }
        public void setBrand(String brand) { this.brand = brand; }
        public String getManufacturer() { return manufacturer; }
        public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
        public String getIngredients() { return ingredients; }
        public void setIngredients(String ingredients) { this.ingredients = ingredients; }
        public String getNutritionInfo() { return nutritionInfo; }
        public void setNutritionInfo(String nutritionInfo) { this.nutritionInfo = nutritionInfo; }
        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
        public Long getCreatedBy() { return createdBy; }
        public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
        public String getStationId() { return stationId; }
        public void setStationId(String stationId) { this.stationId = stationId; }
    }

    public static class UpdateProductRequest {
        private String name;
        private String description;
        private BigDecimal price;
        private Integer stockQuantity;
        private String ingredients;
        private String nutritionInfo;
        
        // getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
        public Integer getStockQuantity() { return stockQuantity; }
        public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
        public String getIngredients() { return ingredients; }
        public void setIngredients(String ingredients) { this.ingredients = ingredients; }
        public String getNutritionInfo() { return nutritionInfo; }
        public void setNutritionInfo(String nutritionInfo) { this.nutritionInfo = nutritionInfo; }
    }

    // Response DTO
    public static class ApiResponse {
        private boolean success;
        private String message;
        private Object data;
        
        public ApiResponse(boolean success, String message, Object data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }
        
        // getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public Object getData() { return data; }
        public void setData(Object data) { this.data = data; }
    }
}