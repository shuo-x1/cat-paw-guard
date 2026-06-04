package com.meituan.hospitalservice.repository;

import com.meituan.hospitalservice.entity.CatFoodProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CatFoodProductRepository extends JpaRepository<CatFoodProduct, Long> {
    
    /**
     * 根据产品编码查找
     */
    Optional<CatFoodProduct> findByProductCode(String productCode);
    
    /**
     * 根据名称查找
     */
    List<CatFoodProduct> findByNameContainingAndStatus(String name, CatFoodProduct.ProductStatus status);
    
    /**
     * 根据站点ID查找产品
     */
    List<CatFoodProduct> findByStationIdAndStatusOrderByCreatedAtDesc(String stationId, CatFoodProduct.ProductStatus status);
    
    /**
     * 分页查询站点产品
     */
    Page<CatFoodProduct> findByStationIdAndStatusOrderByCreatedAtDesc(String stationId, CatFoodProduct.ProductStatus status, Pageable pageable);
    
    /**
     * 根据产品类型查找
     */
    List<CatFoodProduct> findByTypeAndStatus(CatFoodProduct.ProductType type, CatFoodProduct.ProductStatus status);
    
    /**
     * 根据适用年龄查找
     */
    List<CatFoodProduct> findByAgeGroupAndStatus(CatFoodProduct.AgeGroup ageGroup, CatFoodProduct.ProductStatus status);
    
    /**
     * 查找低库存产品
     */
    @Query("SELECT p FROM CatFoodProduct p WHERE p.stockQuantity <= p.minStockLevel AND p.status = 'ACTIVE'")
    List<CatFoodProduct> findLowStockProducts();
    
    /**
     * 多条件查询产品
     */
    @Query("SELECT p FROM CatFoodProduct p WHERE " +
           "(:type IS NULL OR p.type = :type) AND " +
           "(:ageGroup IS NULL OR p.ageGroup = :ageGroup) AND " +
           "(:healthCondition IS NULL OR p.healthCondition = :healthCondition) AND " +
           "p.status = 'ACTIVE'")
    List<CatFoodProduct> findProductsByCriteria(
            @Param("type") CatFoodProduct.ProductType type,
            @Param("ageGroup") CatFoodProduct.AgeGroup ageGroup,
            @Param("healthCondition") CatFoodProduct.HealthCondition healthCondition);
    
    /**
     * 更新库存数量
     */
    @Query("UPDATE CatFoodProduct p SET p.stockQuantity = :quantity WHERE p.id = :productId")
    void updateStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
}