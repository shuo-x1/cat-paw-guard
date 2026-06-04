package com.meituan.hospitalservice.repository;

import com.meituan.hospitalservice.entity.CatSterilizationRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CatSterilizationRecordRepository extends JpaRepository<CatSterilizationRecord, Long> {
    
    /**
     * 根据记录编号查找
     */
    Optional<CatSterilizationRecord> findByRecordNo(String recordNo);
    
    /**
     * 根据猫咪ID查找记录
     */
    List<CatSterilizationRecord> findByCatIdAndStatusOrderBySurgeryDateDesc(String catId, CatSterilizationRecord.RecordStatus status);
    
    /**
     * 根据主人ID查找记录
     */
    List<CatSterilizationRecord> findByOwnerIdAndStatusOrderBySurgeryDateDesc(String ownerId, CatSterilizationRecord.RecordStatus status);
    
    /**
     * 根据站点ID查找记录
     */
    List<CatSterilizationRecord> findByStationIdAndStatusOrderByCreatedAtDesc(String stationId, CatSterilizationRecord.RecordStatus status);
    
    /**
     * 分页查询站点记录
     */
    Page<CatSterilizationRecord> findByStationIdAndStatusOrderByCreatedAtDesc(String stationId, CatSterilizationRecord.RecordStatus status, Pageable pageable);
    
    /**
     * 根据手术医生查找记录
     */
    List<CatSterilizationRecord> findBySurgeonIdAndStatusOrderBySurgeryDateDesc(Long surgeonId, CatSterilizationRecord.RecordStatus status);
    
    /**
     * 根据恢复状态查找记录
     */
    List<CatSterilizationRecord> findByRecoveryStatusAndStatus(CatSterilizationRecord.RecoveryStatus recoveryStatus, CatSterilizationRecord.RecordStatus status);
    
    /**
     * 查找需要复查的记录
     */
    @Query("SELECT r FROM CatSterilizationRecord r WHERE r.followUpDate <= :date AND r.recoveryStatus != 'RECOVERED' AND r.status = 'ACTIVE'")
    List<CatSterilizationRecord> findRecordsNeedingFollowUp(@Param("date") LocalDate date);
    
    /**
     * 查找指定日期范围内的手术记录
     */
    @Query("SELECT r FROM CatSterilizationRecord r WHERE r.surgeryDate BETWEEN :start AND :end AND r.status = 'ACTIVE' ORDER BY r.surgeryDate DESC")
    List<CatSterilizationRecord> findRecordsBySurgeryDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    /**
     * 统计各种恢复状态的数量
     */
    @Query("SELECT r.recoveryStatus, COUNT(r) FROM CatSterilizationRecord r WHERE r.status = 'ACTIVE' GROUP BY r.recoveryStatus")
    List<Object[]> countByRecoveryStatus();
    
    /**
     * 统计各品种绝育数量
     */
    @Query("SELECT r.breed, COUNT(r) FROM CatSterilizationRecord r WHERE r.status = 'ACTIVE' AND r.breed IS NOT NULL GROUP BY r.breed")
    List<Object[]> countByBreed();
}