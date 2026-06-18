package com.track.infrastructure.dao.po;

import javax.persistence.*;
import java.time.LocalDateTime;
/**
 * TrackConfig 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Entity
@Table(name = "track_config")
public class TrackConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String eventName;

    @Column(nullable = false)
    private String eventCode;

    @Column(nullable = false)
    private String eventType;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 36)
    private String pageScreenshotFileId;

    @Column(columnDefinition = "TEXT")
    private String params;

    private String requirementId;

    @Column(columnDefinition = "TEXT")
    private String urlPattern;

    private Long deptId;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @Transient
    private String requirementTitle;

    @Transient
    private String requirementStatus;

    @Transient
    private String requirementStatusLabel;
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
     * getEventName 方法。
     *
     * @return 返回结果。
     */

    public String getEventName() {
        return eventName;
    }
    /**
     * setEventName 方法。
     *
     * @param eventName 参数。
     * @return 返回结果。
     */

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }
    /**
     * getEventCode 方法。
     *
     * @return 返回结果。
     */

    public String getEventCode() {
        return eventCode;
    }
    /**
     * setEventCode 方法。
     *
     * @param eventCode 参数。
     * @return 返回结果。
     */

    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
    }
    /**
     * getEventType 方法。
     *
     * @return 返回结果。
     */

    public String getEventType() {
        return eventType;
    }
    /**
     * setEventType 方法。
     *
     * @param eventType 参数。
     * @return 返回结果。
     */

    public void setEventType(String eventType) {
        this.eventType = eventType;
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
     * getPageScreenshotFileId 方法。
     *
     * @return 返回结果。
     */

    public String getPageScreenshotFileId() {
        return pageScreenshotFileId;
    }
    /**
     * setPageScreenshotFileId 方法。
     *
     * @param pageScreenshotFileId 参数。
     * @return 返回结果。
     */

    public void setPageScreenshotFileId(String pageScreenshotFileId) {
        this.pageScreenshotFileId = pageScreenshotFileId;
    }
    /**
     * getParams 方法。
     *
     * @return 返回结果。
     */

    public String getParams() {
        return params;
    }
    /**
     * setParams 方法。
     *
     * @param params 参数。
     * @return 返回结果。
     */

    public void setParams(String params) {
        this.params = params;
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
     * getUrlPattern 方法。
     *
     * @return 返回结果。
     */

    public String getUrlPattern() {
        return urlPattern;
    }
    /**
     * setUrlPattern 方法。
     *
     * @param urlPattern 参数。
     * @return 返回结果。
     */

    public void setUrlPattern(String urlPattern) {
        this.urlPattern = urlPattern;
    }
    /**
     * getStatus 方法。
     *
     * @return 返回结果。
     */

    public Integer getStatus() {
        return status;
    }
    /**
     * setStatus 方法。
     *
     * @param status 参数。
     * @return 返回结果。
     */

    public void setStatus(Integer status) {
        this.status = status;
    }
    /**
     * getDeptId 方法。
     *
     * @return 返回结果。
     */

    public Long getDeptId() {
        return deptId;
    }
    /**
     * setDeptId 方法。
     *
     * @param deptId 参数。
     * @return 返回结果。
     */

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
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
     * getRequirementTitle 方法。
     *
     * @return 返回结果。
     */

    public String getRequirementTitle() {
        return requirementTitle;
    }
    /**
     * setRequirementTitle 方法。
     *
     * @param requirementTitle 参数。
     * @return 返回结果。
     */

    public void setRequirementTitle(String requirementTitle) {
        this.requirementTitle = requirementTitle;
    }
    /**
     * getRequirementStatus 方法。
     *
     * @return 返回结果。
     */

    public String getRequirementStatus() {
        return requirementStatus;
    }
    /**
     * setRequirementStatus 方法。
     *
     * @param requirementStatus 参数。
     * @return 返回结果。
     */

    public void setRequirementStatus(String requirementStatus) {
        this.requirementStatus = requirementStatus;
    }
    /**
     * getRequirementStatusLabel 方法。
     *
     * @return 返回结果。
     */

    public String getRequirementStatusLabel() {
        return requirementStatusLabel;
    }
    /**
     * setRequirementStatusLabel 方法。
     *
     * @param requirementStatusLabel 参数。
     * @return 返回结果。
     */

    public void setRequirementStatusLabel(String requirementStatusLabel) {
        this.requirementStatusLabel = requirementStatusLabel;
    }
}

