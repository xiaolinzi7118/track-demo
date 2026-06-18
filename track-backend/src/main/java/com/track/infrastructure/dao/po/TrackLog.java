package com.track.infrastructure.dao.po;

import javax.persistence.*;
import java.time.LocalDateTime;
/**
 * TrackLog 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Entity
@Table(name = "track_log")
public class TrackLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String logType;

    @Column(nullable = false, length = 36)
    private String requirementId;

    @Column(nullable = false, length = 32)
    private String actionType;

    @Column(length = 32)
    private String fromStatus;

    @Column(length = 32)
    private String toStatus;

    @Column(length = 500)
    private String opinion;

    @Column(nullable = false)
    private Long operatorId;

    @Column(nullable = false, length = 64)
    private String operatorName;

    private LocalDateTime operateTime;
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
     * getLogType 方法。
     *
     * @return 返回结果。
     */

    public String getLogType() {
        return logType;
    }
    /**
     * setLogType 方法。
     *
     * @param logType 参数。
     * @return 返回结果。
     */

    public void setLogType(String logType) {
        this.logType = logType;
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
     * getFromStatus 方法。
     *
     * @return 返回结果。
     */

    public String getFromStatus() {
        return fromStatus;
    }
    /**
     * setFromStatus 方法。
     *
     * @param fromStatus 参数。
     * @return 返回结果。
     */

    public void setFromStatus(String fromStatus) {
        this.fromStatus = fromStatus;
    }
    /**
     * getToStatus 方法。
     *
     * @return 返回结果。
     */

    public String getToStatus() {
        return toStatus;
    }
    /**
     * setToStatus 方法。
     *
     * @param toStatus 参数。
     * @return 返回结果。
     */

    public void setToStatus(String toStatus) {
        this.toStatus = toStatus;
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
    /**
     * getOperatorId 方法。
     *
     * @return 返回结果。
     */

    public Long getOperatorId() {
        return operatorId;
    }
    /**
     * setOperatorId 方法。
     *
     * @param operatorId 参数。
     * @return 返回结果。
     */

    public void setOperatorId(Long operatorId) {
        this.operatorId = operatorId;
    }
    /**
     * getOperatorName 方法。
     *
     * @return 返回结果。
     */

    public String getOperatorName() {
        return operatorName;
    }
    /**
     * setOperatorName 方法。
     *
     * @param operatorName 参数。
     * @return 返回结果。
     */

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }
    /**
     * getOperateTime 方法。
     *
     * @return 返回结果。
     */

    public LocalDateTime getOperateTime() {
        return operateTime;
    }
    /**
     * setOperateTime 方法。
     *
     * @param operateTime 参数。
     * @return 返回结果。
     */

    public void setOperateTime(LocalDateTime operateTime) {
        this.operateTime = operateTime;
    }
}

