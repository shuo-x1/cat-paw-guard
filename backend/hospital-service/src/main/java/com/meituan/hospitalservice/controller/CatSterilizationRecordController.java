package com.meituan.hospitalservice.controller;

import com.meituan.hospitalservice.entity.CatSterilizationRecord;
import com.meituan.hospitalservice.service.CatSterilizationRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/hospital/sterilization")
@RequiredArgsConstructor
@Slf4j
public class CatSterilizationRecordController {

    private final CatSterilizationRecordService recordService;

    /**
     * 创建绝育记录
     */
    @PostMapping("/record")
    public ResponseEntity<?> createRecord(@Valid @RequestBody CreateRecordRequest request) {
        try {
            CatSterilizationRecord record = recordService.createRecord(
                    request.getCatName(),
                    request.getCatId(),
                    CatSterilizationRecord.CatGender.valueOf(request.getGender()),
                    request.getWeight(),
                    request.getAge(),
                    request.getBreed(),
                    request.getColor(),
                    request.getOwnerId(),
                    request.getOwnerName(),
                    request.getOwnerPhone(),
                    CatSterilizationRecord.SterilizationType.valueOf(request.getSterilizationType()),
                    request.getSurgeonId(),
                    request.getSurgeryDate(),
                    request.getSurgeryNotes(),
                    request.getStationId(),
                    request.getCreatedBy()
            );
            return ResponseEntity.ok(new ApiResponse(true, "记录创建成功", record));
        } catch (Exception e) {
            log.error("创建绝育记录失败", e);
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    /**
     * 更新手术信息
     */
    @PutMapping("/record/{recordNo}")
    public ResponseEntity<?> updateSurgeryInfo(@PathVariable String recordNo,
                                             @Valid @RequestBody UpdateSurgeryRequest request) {
        try {
            CatSterilizationRecord record = recordService.updateSurgeryInfo(
                    recordNo,
                    request.getSurgeryDate(),
                    request.getSurgeryNotes(),
                    request.getRecoveryStatus() != null ? 
                        CatSterilizationRecord.RecoveryStatus.valueOf(request.getRecoveryStatus()) : null
            );
            return ResponseEntity.ok(new ApiResponse(true, "手术信息更新成功", record));
        } catch (Exception e) {
            log.error("更新手术信息失败", e);
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    /**
     * 更新复查信息
     */
    @PutMapping("/record/{recordNo}/follow-up")
    public ResponseEntity<?> updateFollowUpInfo(@PathVariable String recordNo,
                                              @Valid @RequestBody UpdateFollowUpRequest request) {
        try {
            CatSterilizationRecord record = recordService.updateFollowUpInfo(
                    recordNo,
                    request.getFollowUpDate(),
                    request.getFollowUpNotes(),
                    request.getRecoveryStatus() != null ? 
                        CatSterilizationRecord.RecoveryStatus.valueOf(request.getRecoveryStatus()) : null
            );
            return ResponseEntity.ok(new ApiResponse(true, "复查信息更新成功", record));
        } catch (Exception e) {
            log.error("更新复查信息失败", e);
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage(), null));
        }
    }

    /**
     * 获取记录详情
     */
    @GetMapping("/record/{recordNo}")
    public ResponseEntity<?> getRecord(@PathVariable String recordNo) {
        try {
            return recordService.getRecordByNo(recordNo)
                    .map(record -> ResponseEntity.ok(new ApiResponse(true, "获取成功", record)))
                    .orElse(ResponseEntity.badRequest().body(new ApiResponse(false, "记录不存在", null)));
        } catch (Exception e) {
            log.error("获取记录详情失败", e);
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "服务器错误", null));
        }
    }

    /**
     * 获取猫咪的绝育记录
     */
    @GetMapping("/cat/{catId}")
    public ResponseEntity<?> getRecordsByCatId(@PathVariable String catId) {
        try {
            List<CatSterilizationRecord> records = recordService.getRecordsByCatId(catId);
            return ResponseEntity.ok(new ApiResponse(true, "获取成功", records));
        } catch (Exception e) {
            log.error("获取猫咪记录失败", e);
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "服务器错误", null));
        }
    }

    /**
     * 获取主人的绝育记录
     */
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<?> getRecordsByOwnerId(@PathVariable String ownerId) {
        try {
            List<CatSterilizationRecord> records = recordService.getRecordsByOwnerId(ownerId);
            return ResponseEntity.ok(new ApiResponse(true, "获取成功", records));
        } catch (Exception e) {
            log.error("获取主人记录失败", e);
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "服务器错误", null));
        }
    }

    /**
     * 获取站点记录列表
     */
    @GetMapping("/station/{stationId}")
    public ResponseEntity<?> getStationRecords(@PathVariable String stationId,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "10") int size) {
        try {
            Page<CatSterilizationRecord> records = recordService.getStationRecords(
                    stationId, PageRequest.of(page, size));
            return ResponseEntity.ok(new ApiResponse(true, "获取成功", records));
        } catch (Exception e) {
            log.error("获取站点记录失败", e);
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "服务器错误", null));
        }
    }

    /**
     * 获取需要复查的记录
     */
    @GetMapping("/follow-up-required")
    public ResponseEntity<?> getRecordsNeedingFollowUp() {
        try {
            List<CatSterilizationRecord> records = recordService.getRecordsNeedingFollowUp();
            return ResponseEntity.ok(new ApiResponse(true, "获取成功", records));
        } catch (Exception e) {
            log.error("获取需要复查的记录失败", e);
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "服务器错误", null));
        }
    }

    /**
     * 获取医生的手术记录
     */
    @GetMapping("/surgeon/{surgeonId}")
    public ResponseEntity<?> getRecordsBySurgeonId(@PathVariable Long surgeonId) {
        try {
            List<CatSterilizationRecord> records = recordService.getRecordsBySurgeonId(surgeonId);
            return ResponseEntity.ok(new ApiResponse(true, "获取成功", records));
        } catch (Exception e) {
            log.error("获取医生记录失败", e);
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "服务器错误", null));
        }
    }

    /**
     * 统计恢复状态
     */
    @GetMapping("/stats/recovery")
    public ResponseEntity<?> getRecoveryStats() {
        try {
            List<Object[]> stats = recordService.getRecoveryStatusStats();
            return ResponseEntity.ok(new ApiResponse(true, "获取成功", stats));
        } catch (Exception e) {
            log.error("获取恢复统计失败", e);
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "服务器错误", null));
        }
    }

    /**
     * 统计品种分布
     */
    @GetMapping("/stats/breed")
    public ResponseEntity<?> getBreedStats() {
        try {
            List<Object[]> stats = recordService.getBreedStats();
            return ResponseEntity.ok(new ApiResponse(true, "获取成功", stats));
        } catch (Exception e) {
            log.error("获取品种统计失败", e);
            return ResponseEntity.internalServerError().body(new ApiResponse(false, "服务器错误", null));
        }
    }

    // Request DTOs
    public static class CreateRecordRequest {
        private String catName;
        private String catId;
        private String gender;
        private Double weight;
        private Integer age;
        private String breed;
        private String color;
        private String ownerId;
        private String ownerName;
        private String ownerPhone;
        private String sterilizationType;
        private Long surgeonId;
        private LocalDateTime surgeryDate;
        private String surgeryNotes;
        private String stationId;
        private Long createdBy;
        
        // getters and setters
        public String getCatName() { return catName; }
        public void setCatName(String catName) { this.catName = catName; }
        public String getCatId() { return catId; }
        public void setCatId(String catId) { this.catId = catId; }
        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }
        public Double getWeight() { return weight; }
        public void setWeight(Double weight) { this.weight = weight; }
        public Integer getAge() { return age; }
        public void setAge(Integer age) { this.age = age; }
        public String getBreed() { return breed; }
        public void setBreed(String breed) { this.breed = breed; }
        public String getColor() { return color; }
        public void setColor(String color) { this.color = color; }
        public String getOwnerId() { return ownerId; }
        public void setOwnerId(String ownerId) { this.ownerId = ownerId; }
        public String getOwnerName() { return ownerName; }
        public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
        public String getOwnerPhone() { return ownerPhone; }
        public void setOwnerPhone(String ownerPhone) { this.ownerPhone = ownerPhone; }
        public String getSterilizationType() { return sterilizationType; }
        public void setSterilizationType(String sterilizationType) { this.sterilizationType = sterilizationType; }
        public Long getSurgeonId() { return surgeonId; }
        public void setSurgeonId(Long surgeonId) { this.surgeonId = surgeonId; }
        public LocalDateTime getSurgeryDate() { return surgeryDate; }
        public void setSurgeryDate(LocalDateTime surgeryDate) { this.surgeryDate = surgeryDate; }
        public String getSurgeryNotes() { return surgeryNotes; }
        public void setSurgeryNotes(String surgeryNotes) { this.surgeryNotes = surgeryNotes; }
        public String getStationId() { return stationId; }
        public void setStationId(String stationId) { this.stationId = stationId; }
        public Long getCreatedBy() { return createdBy; }
        public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
    }

    public static class UpdateSurgeryRequest {
        private LocalDateTime surgeryDate;
        private String surgeryNotes;
        private String recoveryStatus;
        
        // getters and setters
        public LocalDateTime getSurgeryDate() { return surgeryDate; }
        public void setSurgeryDate(LocalDateTime surgeryDate) { this.surgeryDate = surgeryDate; }
        public String getSurgeryNotes() { return surgeryNotes; }
        public void setSurgeryNotes(String surgeryNotes) { this.surgeryNotes = surgeryNotes; }
        public String getRecoveryStatus() { return recoveryStatus; }
        public void setRecoveryStatus(String recoveryStatus) { this.recoveryStatus = recoveryStatus; }
    }

    public static class UpdateFollowUpRequest {
        private java.time.LocalDate followUpDate;
        private String followUpNotes;
        private String recoveryStatus;
        
        // getters and setters
        public java.time.LocalDate getFollowUpDate() { return followUpDate; }
        public void setFollowUpDate(java.time.LocalDate followUpDate) { this.followUpDate = followUpDate; }
        public String getFollowUpNotes() { return followUpNotes; }
        public void setFollowUpNotes(String followUpNotes) { this.followUpNotes = followUpNotes; }
        public String getRecoveryStatus() { return recoveryStatus; }
        public void setRecoveryStatus(String recoveryStatus) { this.recoveryStatus = recoveryStatus; }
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