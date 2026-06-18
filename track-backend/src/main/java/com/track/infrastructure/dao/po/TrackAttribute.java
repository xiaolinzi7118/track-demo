package com.track.infrastructure.dao.po;

import javax.persistence.*;
import java.time.LocalDateTime;
/**
 * TrackAttribute 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Entity
@Table(name = "track_attribute")
public class TrackAttribute {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String attributeId;

    private String attributeName;

    private String attributeField;

    private String attributeType;

    private String sourceType;

    private String sourceValue;

    private Long interfaceId;

    private String interfacePath;

    private String defaultValue;

    private Integer status;

    private String createBy;

    private String updateBy;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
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
     * getAttributeId 方法。
     *
     * @return 返回结果。
     */

    public String getAttributeId() {
        return attributeId;
    }
    /**
     * setAttributeId 方法。
     *
     * @param attributeId 参数。
     * @return 返回结果。
     */

    public void setAttributeId(String attributeId) {
        this.attributeId = attributeId;
    }
    /**
     * getAttributeName 方法。
     *
     * @return 返回结果。
     */

    public String getAttributeName() {
        return attributeName;
    }
    /**
     * setAttributeName 方法。
     *
     * @param attributeName 参数。
     * @return 返回结果。
     */

    public void setAttributeName(String attributeName) {
        this.attributeName = attributeName;
    }
    /**
     * getAttributeField 方法。
     *
     * @return 返回结果。
     */

    public String getAttributeField() {
        return attributeField;
    }
    /**
     * setAttributeField 方法。
     *
     * @param attributeField 参数。
     * @return 返回结果。
     */

    public void setAttributeField(String attributeField) {
        this.attributeField = attributeField;
    }
    /**
     * getAttributeType 方法。
     *
     * @return 返回结果。
     */

    public String getAttributeType() {
        return attributeType;
    }
    /**
     * setAttributeType 方法。
     *
     * @param attributeType 参数。
     * @return 返回结果。
     */

    public void setAttributeType(String attributeType) {
        this.attributeType = attributeType;
    }
    /**
     * getSourceType 方法。
     *
     * @return 返回结果。
     */

    public String getSourceType() {
        return sourceType;
    }
    /**
     * setSourceType 方法。
     *
     * @param sourceType 参数。
     * @return 返回结果。
     */

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }
    /**
     * getSourceValue 方法。
     *
     * @return 返回结果。
     */

    public String getSourceValue() {
        return sourceValue;
    }
    /**
     * setSourceValue 方法。
     *
     * @param sourceValue 参数。
     * @return 返回结果。
     */

    public void setSourceValue(String sourceValue) {
        this.sourceValue = sourceValue;
    }
    /**
     * getInterfaceId 方法。
     *
     * @return 返回结果。
     */

    public Long getInterfaceId() {
        return interfaceId;
    }
    /**
     * setInterfaceId 方法。
     *
     * @param interfaceId 参数。
     * @return 返回结果。
     */

    public void setInterfaceId(Long interfaceId) {
        this.interfaceId = interfaceId;
    }
    /**
     * getInterfacePath 方法。
     *
     * @return 返回结果。
     */

    public String getInterfacePath() {
        return interfacePath;
    }
    /**
     * setInterfacePath 方法。
     *
     * @param interfacePath 参数。
     * @return 返回结果。
     */

    public void setInterfacePath(String interfacePath) {
        this.interfacePath = interfacePath;
    }
    /**
     * getDefaultValue 方法。
     *
     * @return 返回结果。
     */

    public String getDefaultValue() {
        return defaultValue;
    }
    /**
     * setDefaultValue 方法。
     *
     * @param defaultValue 参数。
     * @return 返回结果。
     */

    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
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
     * getCreateBy 方法。
     *
     * @return 返回结果。
     */

    public String getCreateBy() {
        return createBy;
    }
    /**
     * setCreateBy 方法。
     *
     * @param createBy 参数。
     * @return 返回结果。
     */

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }
    /**
     * getUpdateBy 方法。
     *
     * @return 返回结果。
     */

    public String getUpdateBy() {
        return updateBy;
    }
    /**
     * setUpdateBy 方法。
     *
     * @param updateBy 参数。
     * @return 返回结果。
     */

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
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
}

