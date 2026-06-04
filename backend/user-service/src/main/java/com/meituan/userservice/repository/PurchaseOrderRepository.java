package com.meituan.userservice.repository;

import com.meituan.userservice.entity.PurchaseOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    
    /**
     * 根据订单号查找订单
     */
    Optional<PurchaseOrder> findByOrderNo(String orderNo);
    
    /**
     * 根据用户ID查找订单
     */
    List<PurchaseOrder> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * 分页查询用户订单
     */
    Page<PurchaseOrder> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    /**
     * 根据站点ID查找订单
     */
    List<PurchaseOrder> findByStationIdOrderByCreatedAtDesc(String stationId);
    
    /**
     * 根据状态查找订单
     */
    List<PurchaseOrder> findByStatusOrderByCreatedAtDesc(PurchaseOrder.OrderStatus status);
    
    /**
     * 查询指定时间范围内的订单
     */
    @Query("SELECT o FROM PurchaseOrder o WHERE o.createdAt BETWEEN :start AND :end ORDER BY o.createdAt DESC")
    List<PurchaseOrder> findOrdersByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    /**
     * 统计用户购买金额
     */
    @Query("SELECT SUM(o.finalAmount) FROM PurchaseOrder o WHERE o.user.id = :userId AND o.status = 'COMPLETED'")
    Double getTotalPurchaseAmountByUser(@Param("userId") Long userId);
    
    /**
     * 统计站点销售数据
     */
    @Query("SELECT COUNT(o), SUM(o.finalAmount) FROM PurchaseOrder o WHERE o.stationId = :stationId AND o.status = 'COMPLETED'")
    Object[] getStationSalesStats(@Param("stationId") String stationId);
}