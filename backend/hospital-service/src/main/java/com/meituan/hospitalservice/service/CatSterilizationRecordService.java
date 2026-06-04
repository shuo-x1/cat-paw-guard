package com.meituan.hospitalservice.service;

import com.meituan.hospitalservice.entity.CatSterilizationRecord;
import com.meituan.hospitalservice.entity.HospitalStaff;
import com.meituan.hospitalservice.repository.CatSterilizationRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CatSterilizationRecordService {

    private final CatSterilizationRecordRepository recordRepository;
    private final HospitalStaffService staffService;

    /**
     * 创建绝育记录
     */
    public CatSterilizationRecord createRecord(String catName, String catId, CatSterilizationRecord.CatGender gender,
                                              Double weight, Integer age, String breed, String color,
                                              String ownerId, String ownerName, String ownerPhone,
                                              CatSterilizationRecord.SterilizationType sterilizationType,
                                              Long surgeonId, LocalDateTime surgeryDate, String surgeryNotes,
                                              String stationId, Long createdBy) {
        
        log.info("创建绝育记录: catName={}, catId={}", catName, catId);
        
        CatSterilizationRecord record = new CatSterilizationRecord();
        record.setRecordNo(generateRecordNo());
        record.setCatName(catName);
        record.setCatId(catId);
        record.setGender(gender);
        record.setWeight(weight);
        record.setAge(age);
        record.setBreed(breed);
        record.setColor(color);
        record.setOwnerId(ownerId);
        record.setOwnerName(ownerName);
        record.setOwnerPhone(ownerPhone);
        record.setSterilizationType(sterilizationType);
        record.setSurgeonId(surgeonId);
        record.setSurgeonName(getSurgeonName(surgeonId));
        record.setSurgeryDate(surgeryDate);
        record.setSurgeryNotes(surgeryNotes);
        record.setRecoveryStatus(CatSterilizationRecord.RecoveryStatus.PRE_SURGERY);
        record.setStationId(stationId);
        record.setCreatedBy(createdBy);
        record.setFollowUpDate(surgeryDate.plusDays(14).toLocalDate());

        return recordRepository.save(record);
    }

    /**
     * 更新手术信息
     */
    public CatSterilizationRecord updateSurgeryInfo(String recordNo, LocalDateTime surgeryDate,
                                                   String surgeryNotes, CatSterilizationRecord.RecoveryStatus recoveryStatus) {
        
        CatSterilizationRecord record = recordRepository.findByRecordNo(recordNo)
                .orElseThrow(() -> new RuntimeException("记录不存在"));

        if (surgeryDate != null) record.setSurgeryDate(surgeryDate);
        if (surgeryNotes != null) record.setSurgeryNotes(surgeryNotes);
        if (recoveryStatus != null) record.setRecoveryStatus(recoveryStatus);

        return recordRepository.save(record);
    }

    /**
     * 更新复查信息
     */
    public CatSterilizationRecord updateFollowUpInfo(String recordNo, LocalDate followUpDate,
                                                    String followUpNotes, CatSterilizationRecord.RecoveryStatus recoveryStatus) {
        
        CatSterilizationRecord record = recordRepository.findByRecordNo(recordNo)
                .orElseThrow(() -> new RuntimeException("记录不存在"));

        if (followUpDate != null) record.setFollowUpDate(followUpDate);
        if (followUpNotes != null) record.setFollowUpNotes(followUpNotes);
        if (recoveryStatus != null) record.setRecoveryStatus(recoveryStatus);

        return recordRepository.save(record);
    }

    /**
     * 根据记录编号获取记录
     */
    @Transactional(readOnly = true)
    public Optional<CatSterilizationRecord> getRecordByNo(String recordNo) {
        return recordRepository.findByRecordNo(recordNo);
    }

    /**
     * 根据猫咪ID获取记录
     */
    @Transactional(readOnly = true)
    public List<CatSterilizationRecord> getRecordsByCatId(String catId) {
        return recordRepository.findByCatIdAndStatusOrderBySurgeryDateDesc(catId, CatSterilizationRecord.RecordStatus.ACTIVE);
    }

    /**
     * 根据主人ID获取记录
     */
    @Transactional(readOnly = true)
    public List<CatSterilizationRecord> getRecordsByOwnerId(String ownerId) {
        return recordRepository.findByOwnerIdAndStatusOrderBySurgeryDateDesc(ownerId, CatSterilizationRecord.RecordStatus.ACTIVE);
    }

    /**
     * 获取站点记录列表
     */
    @Transactional(readOnly = true)
    public List<CatSterilizationRecord> getStationRecords(String stationId) {
        return recordRepository.findByStationIdAndStatusOrderByCreatedAtDesc(stationId, CatSterilizationRecord.RecordStatus.ACTIVE);
    }

    /**
     * 分页获取站点记录
     */
    @Transactional(readOnly = true)
    public Page<CatSterilizationRecord> getStationRecords(String stationId, Pageable pageable) {
        return recordRepository.findByStationIdAndStatusOrderByCreatedAtDesc(stationId, CatSterilizationRecord.RecordStatus.ACTIVE, pageable);
    }

    /**
     * 获取需要复查的记录
     */
    @Transactional(readOnly = true)
    public List<CatSterilizationRecord> getRecordsNeedingFollowUp() {
        return recordRepository.findRecordsNeedingFollowUp(LocalDate.now());
    }

    /**
     * 获取指定医生的手术记录
     */
    @Transactional(readOnly = true)
    public List<CatSterilizationRecord> getRecordsBySurgeonId(Long surgeonId) {
        return recordRepository.findBySurgeonIdAndStatusOrderBySurgeryDateDesc(surgeonId, CatSterilizationRecord.RecordStatus.ACTIVE);
    }

    /**
     * 获取指定时间范围内的记录
     */
    @Transactional(readOnly = true)
    public List<CatSterilizationRecord> getRecordsByDateRange(LocalDateTime start, LocalDateTime end) {
        return recordRepository.findRecordsBySurgeryDateRange(start, end);
    }

    /**
     * 统计恢复状态
     */
    @Transactional(readOnly = true)
    public List<Object[]> getRecoveryStatusStats() {
        return recordRepository.countByRecoveryStatus();
    }

    /**
     * 统计品种分布
     */
    @Transactional(readOnly = true)
    public List<Object[]> getBreedStats() {
        return recordRepository.countByBreed();
    }

    /**
     * 更新记录状态
     */
    public CatSterilizationRecord updateRecordStatus(String recordNo, CatSterilizationRecord.RecordStatus status) {
        CatSterilizationRecord record = recordRepository.findByRecordNo(recordNo)
                .orElseThrow(() -> new RuntimeException("记录不存在"));
        
        record.setStatus(status);
        return recordRepository.save(record);
    }

    /**
     * 生成记录编号
     */
    private String generateRecordNo() {
        long timestamp = System.currentTimeMillis();
        String uuid = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "STERIL" + timestamp + uuid;
    }

    /**
     * 获取医生姓名
     */
    private String getSurgeonName(Long surgeonId) {
        return staffService.getStaffById(surgeonId)
                .map(HospitalStaff::getName)
                .orElse("未知医生");
    }

    /**
     * 定时任务：提醒复查
     */
    @Scheduled(cron = "0 0 8 * * ?")
    public void scheduleFollowUpReminder() {
        log.info("开始检查需要复查的记录");
        
        List<CatSterilizationRecord> recordsNeedingFollowUp = getRecordsNeedingFollowUp();
        for (CatSterilizationRecord record : recordsNeedingFollowUp) {
            log.info("需要复查: 记录编号={}, 猫咪名字={}, 主人电话={}, 复查日期={}",
                    record.getRecordNo(), record.getCatName(), record.getOwnerPhone(), record.getFollowUpDate());
        }
        
        log.info("复查提醒检查完成，共{}条记录需要复查", recordsNeedingFollowUp.size());
    }
}