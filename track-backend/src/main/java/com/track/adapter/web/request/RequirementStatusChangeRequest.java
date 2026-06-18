package com.track.adapter.web.request;
/**
 * RequirementStatusChangeRequest 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

public class RequirementStatusChangeRequest {
    private String requirementId;
    private String targetStatus;
    private String opinion;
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
     * getTargetStatus 方法。
     *
     * @return 返回结果。
     */

    public String getTargetStatus() {
        return targetStatus;
    }
    /**
     * setTargetStatus 方法。
     *
     * @param targetStatus 参数。
     * @return 返回结果。
     */

    public void setTargetStatus(String targetStatus) {
        this.targetStatus = targetStatus;
    }
    /**
     * getOpinion 方法。
     *
     * @return 返回结果。
     */

    public String getOpinion() {
        return opinion;
    }
    /**
     * setOpinion 方法。
     *
     * @param opinion 参数。
     * @return 返回结果。
     */

    public void setOpinion(String opinion) {
        this.opinion = opinion;
    }
}

