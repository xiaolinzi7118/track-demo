package com.track.infrastructure.dao.po;

import javax.persistence.*;
import java.time.LocalDateTime;
/**
 * TrackData 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Entity
@Table(name = "track_data")
public class TrackData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String eventCode;

    @Column(nullable = false)
    private String eventType;

    private String url;

    @Column(columnDefinition = "TEXT")
    private String params;

    private String userId;

    private String sessionId;

    private String userAgent;

    private String ip;

    private Long duration;

    private Long deptId;

    private LocalDateTime eventTime;

    private LocalDateTime createTime;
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
     * getUrl 方法。
     *
     * @return 返回结果。
     */

    public String getUrl() {
        return url;
    }
    /**
     * setUrl 方法。
     *
     * @param url 参数。
     * @return 返回结果。
     */

    public void setUrl(String url) {
        this.url = url;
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
     * getUserId 方法。
     *
     * @return 返回结果。
     */

    public String getUserId() {
        return userId;
    }
    /**
     * setUserId 方法。
     *
     * @param userId 参数。
     * @return 返回结果。
     */

    public void setUserId(String userId) {
        this.userId = userId;
    }
    /**
     * getSessionId 方法。
     *
     * @return 返回结果。
     */

    public String getSessionId() {
        return sessionId;
    }
    /**
     * setSessionId 方法。
     *
     * @param sessionId 参数。
     * @return 返回结果。
     */

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    /**
     * getUserAgent 方法。
     *
     * @return 返回结果。
     */

    public String getUserAgent() {
        return userAgent;
    }
    /**
     * setUserAgent 方法。
     *
     * @param userAgent 参数。
     * @return 返回结果。
     */

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }
    /**
     * getIp 方法。
     *
     * @return 返回结果。
     */

    public String getIp() {
        return ip;
    }
    /**
     * setIp 方法。
     *
     * @param ip 参数。
     * @return 返回结果。
     */

    public void setIp(String ip) {
        this.ip = ip;
    }
    /**
     * getDuration 方法。
     *
     * @return 返回结果。
     */

    public Long getDuration() {
        return duration;
    }
    /**
     * setDuration 方法。
     *
     * @param duration 参数。
     * @return 返回结果。
     */

    public void setDuration(Long duration) {
        this.duration = duration;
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
     * getEventTime 方法。
     *
     * @return 返回结果。
     */

    public LocalDateTime getEventTime() {
        return eventTime;
    }
    /**
     * setEventTime 方法。
     *
     * @param eventTime 参数。
     * @return 返回结果。
     */

    public void setEventTime(LocalDateTime eventTime) {
        this.eventTime = eventTime;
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
}

