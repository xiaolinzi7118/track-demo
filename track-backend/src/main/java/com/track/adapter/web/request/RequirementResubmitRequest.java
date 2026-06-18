package com.track.adapter.web.request;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
/**
 * RequirementResubmitRequest 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

public class RequirementResubmitRequest {
    private String requirementId;
    private String title;
    private String businessLineCode;
    private String priority;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expectedOnlineDate;

    private String devTeamCode;
    private String description;
    private String screenshotFileId;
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
}

