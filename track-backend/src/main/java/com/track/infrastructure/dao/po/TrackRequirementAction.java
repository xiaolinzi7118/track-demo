package com.track.infrastructure.dao.po;
/**
 * TrackRequirementAction 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

public class TrackRequirementAction {
    private String actionType;
    private String targetStatus;
    private Boolean needOpinion;
    /**
     * getActionType 方法。
     *
     * @return 返回结果。
     */

    public String getActionType() {
        return actionType;
    }
    /**
     * setActionType 方法。
     *
     * @param actionType 参数。
     * @return 返回结果。
     */

    public void setActionType(String actionType) {
        this.actionType = actionType;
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
     * getNeedOpinion 方法。
     *
     * @return 返回结果。
     */

    public Boolean getNeedOpinion() {
        return needOpinion;
    }
    /**
     * setNeedOpinion 方法。
     *
     * @param needOpinion 参数。
     * @return 返回结果。
     */

    public void setNeedOpinion(Boolean needOpinion) {
        this.needOpinion = needOpinion;
    }
}

