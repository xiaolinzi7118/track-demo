package com.track.infrastructure.dao.po;

import com.fasterxml.jackson.annotation.JsonFormat;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
/**
 * TrackRequirement 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Entity
@Table(name = "track_requirement")
public class TrackRequirement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 36)
    private String requirementId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(nullable = false, length = 8)
    private String priority;

    @Column(nullable = false, length = 64)
    private String businessLineCode;

    @Column(nullable = false, length = 128)
    private String businessLineName;

    @Column(nullable = false, length = 64)
    private String devTeamCode;

    @Column(nullable = false, length = 128)
    private String devTeamName;

    @Column(nullable = false)
    private Long devTeamDeptId;

    @Column(nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expectedOnlineDate;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 36)
    private String screenshotFileId;

    @Column(nullable = false)
    private Long proposerId;

    @Column(nullable = false, length = 64)
    private String proposerName;

    @Column(nullable = false, length = 128)
    private String department;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @Transient
    private List<TrackRequirementAction> availableActions;

    @Transient
    private List<TrackLog> logs;
    /**
     * getId 方法。
     *
     * @return 返回结果。
     */

    public Long getId() {
        return id;
    }
    /**
     * setId 方法。
     *
     * @param id 参数。
     * @return 返回结果。
     */

    public void setId(Long id) {
        this.id = id;
    }
    /**
     * getRequirementId 方法。
     *
     * @return 返回结果。
     */

    public String getRequirementId() {
        return requirementId;
    }
    /**
     * setRequirementId 方法。
     *
     * @param requirementId 参数。
     * @return 返回结果。
     */

    public void setRequirementId(String requirementId) {
        this.requirementId = requirementId;
    }
    /**
     * getTitle 方法。
     *
     * @return 返回结果。
     */

    public String getTitle() {
        return title;
    }
    /**
     * setTitle 方法。
     *
     * @param title 参数。
     * @return 返回结果。
     */

    public void setTitle(String title) {
        this.title = title;
    }
    /**
     * getStatus 方法。
     *
     * @return 返回结果。
     */

    public String getStatus() {
        return status;
    }
    /**
     * setStatus 方法。
     *
     * @param status 参数。
     * @return 返回结果。
     */

    public void setStatus(String status) {
        this.status = status;
    }
    /**
     * getPriority 方法。
     *
     * @return 返回结果。
     */

    public String getPriority() {
        return priority;
    }
    /**
     * setPriority 方法。
     *
     * @param priority 参数。
     * @return 返回结果。
     */

    public void setPriority(String priority) {
        this.priority = priority;
    }
    /**
     * getBusinessLineCode 方法。
     *
     * @return 返回结果。
     */

    public String getBusinessLineCode() {
        return businessLineCode;
    }
    /**
     * setBusinessLineCode 方法。
     *
     * @param businessLineCode 参数。
     * @return 返回结果。
     */

    public void setBusinessLineCode(String businessLineCode) {
        this.businessLineCode = businessLineCode;
    }
    /**
     * getBusinessLineName 方法。
     *
     * @return 返回结果。
     */

    public String getBusinessLineName() {
        return businessLineName;
    }
    /**
     * setBusinessLineName 方法。
     *
     * @param businessLineName 参数。
     * @return 返回结果。
     */

    public void setBusinessLineName(String businessLineName) {
        this.businessLineName = businessLineName;
    }
    /**
     * getDevTeamCode 方法。
     *
     * @return 返回结果。
     */

    public String getDevTeamCode() {
        return devTeamCode;
    }
    /**
     * setDevTeamCode 方法。
     *
     * @param devTeamCode 参数。
     * @return 返回结果。
     */

    public void setDevTeamCode(String devTeamCode) {
        this.devTeamCode = devTeamCode;
    }
    /**
     * getDevTeamName 方法。
     *
     * @return 返回结果。
     */

    public String getDevTeamName() {
        return devTeamName;
    }
    /**
     * setDevTeamName 方法。
     *
     * @param devTeamName 参数。
     * @return 返回结果。
     */

    public void setDevTeamName(String devTeamName) {
        this.devTeamName = devTeamName;
    }
    /**
     * getDevTeamDeptId 方法。
     *
     * @return 返回结果。
     */

    public Long getDevTeamDeptId() {
        return devTeamDeptId;
    }
    /**
     * setDevTeamDeptId 方法。
     *
     * @param devTeamDeptId 参数。
     * @return 返回结果。
     */

    public void setDevTeamDeptId(Long devTeamDeptId) {
        this.devTeamDeptId = devTeamDeptId;
    }
    /**
     * getExpectedOnlineDate 方法。
     *
     * @return 返回结果。
     */

    public LocalDate getExpectedOnlineDate() {
        return expectedOnlineDate;
    }
    /**
     * setExpectedOnlineDate 方法。
     *
     * @param expectedOnlineDate 参数。
     * @return 返回结果。
     */

    public void setExpectedOnlineDate(LocalDate expectedOnlineDate) {
        this.expectedOnlineDate = expectedOnlineDate;
    }
    /**
     * getDescription 方法。
     *
     * @return 返回结果。
     */

    public String getDescription() {
        return description;
    }
    /**
     * setDescription 方法。
     *
     * @param description 参数。
     * @return 返回结果。
     */

    public void setDescription(String description) {
        this.description = description;
    }
    /**
     * getScreenshotFileId 方法。
     *
     * @return 返回结果。
     */

    public String getScreenshotFileId() {
        return screenshotFileId;
    }
    /**
     * setScreenshotFileId 方法。
     *
     * @param screenshotFileId 参数。
     * @return 返回结果。
     */

    public void setScreenshotFileId(String screenshotFileId) {
        this.screenshotFileId = screenshotFileId;
    }
    /**
     * getProposerId 方法。
     *
     * @return 返回结果。
     */

    public Long getProposerId() {
        return proposerId;
    }
    /**
     * setProposerId 方法。
     *
     * @param proposerId 参数。
     * @return 返回结果。
     */

    public void setProposerId(Long proposerId) {
        this.proposerId = proposerId;
    }
    /**
     * getProposerName 方法。
     *
     * @return 返回结果。
     */

    public String getProposerName() {
        return proposerName;
    }
    /**
     * setProposerName 方法。
     *
     * @param proposerName 参数。
     * @return 返回结果。
     */

    public void setProposerName(String proposerName) {
        this.proposerName = proposerName;
    }
    /**
     * getDepartment 方法。
     *
     * @return 返回结果。
     */

    public String getDepartment() {
        return department;
    }
    /**
     * setDepartment 方法。
     *
     * @param department 参数。
     * @return 返回结果。
     */

    public void setDepartment(String department) {
        this.department = department;
    }
    /**
     * getCreateTime 方法。
     *
     * @return 返回结果。
     */

    public LocalDateTime getCreateTime() {
        return createTime;
    }
    /**
     * setCreateTime 方法。
     *
     * @param createTime 参数。
     * @return 返回结果。
     */

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    /**
     * getUpdateTime 方法。
     *
     * @return 返回结果。
     */

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }
    /**
     * setUpdateTime 方法。
     *
     * @param updateTime 参数。
     * @return 返回结果。
     */

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
    /**
     * getAvailableActions 方法。
     *
     * @return 返回结果。
     */

    public List<TrackRequirementAction> getAvailableActions() {
        return availableActions;
    }
    /**
     * setAvailableActions 方法。
     *
     * @param availableActions 参数。
     * @return 返回结果。
     */

    public void setAvailableActions(List<TrackRequirementAction> availableActions) {
        this.availableActions = availableActions;
    }
    /**
     * getLogs 方法。
     *
     * @return 返回结果。
     */

    public List<TrackLog> getLogs() {
        return logs;
    }
    /**
     * setLogs 方法。
     *
     * @param logs 参数。
     * @return 返回结果。
     */

    public void setLogs(List<TrackLog> logs) {
        this.logs = logs;
    }
}

