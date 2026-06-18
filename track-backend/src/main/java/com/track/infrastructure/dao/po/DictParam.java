package com.track.infrastructure.dao.po;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
/**
 * DictParam 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Entity
@Table(name = "dict_param")
public class DictParam {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String paramId;

    @Column(nullable = false)
    private String paramName;

    @Column(nullable = false)
    private Integer isSystem;

    @Column(nullable = false)
    private Integer status;

    private String createBy;

    private String updateBy;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @Transient
    private List<DictParamItem> items;

    @Transient
    private List<Long> deletedItemIds;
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
     * getParamId 方法。
     *
     * @return 返回结果。
     */

    public String getParamId() {
        return paramId;
    }
    /**
     * setParamId 方法。
     *
     * @param paramId 参数。
     * @return 返回结果。
     */

    public void setParamId(String paramId) {
        this.paramId = paramId;
    }
    /**
     * getParamName 方法。
     *
     * @return 返回结果。
     */

    public String getParamName() {
        return paramName;
    }
    /**
     * setParamName 方法。
     *
     * @param paramName 参数。
     * @return 返回结果。
     */

    public void setParamName(String paramName) {
        this.paramName = paramName;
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
     * getIsSystem 方法。
     *
     * @return 返回结果。
     */

    public Integer getIsSystem() {
        return isSystem;
    }
    /**
     * setIsSystem 方法。
     *
     * @param isSystem 参数。
     * @return 返回结果。
     */

    public void setIsSystem(Integer isSystem) {
        this.isSystem = isSystem;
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
    /**
     * getItems 方法。
     *
     * @return 返回结果。
     */

    public List<DictParamItem> getItems() {
        return items;
    }
    /**
     * setItems 方法。
     *
     * @param items 参数。
     * @return 返回结果。
     */

    public void setItems(List<DictParamItem> items) {
        this.items = items;
    }
    /**
     * getDeletedItemIds 方法。
     *
     * @return 返回结果。
     */

    public List<Long> getDeletedItemIds() {
        return deletedItemIds;
    }
    /**
     * setDeletedItemIds 方法。
     *
     * @param deletedItemIds 参数。
     * @return 返回结果。
     */

    public void setDeletedItemIds(List<Long> deletedItemIds) {
        this.deletedItemIds = deletedItemIds;
    }
}

