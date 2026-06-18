package com.track.infrastructure.dao.po;

import javax.persistence.*;
import java.time.LocalDateTime;
/**
 * ApiInterface 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Entity
@Table(name = "api_interface")
public class ApiInterface {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String path;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Long deptId;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @Transient
    private Boolean referenced;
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
     * getName 方法。
     *
     * @return 返回结果。
     */

    public String getName() {
        return name;
    }
    /**
     * setName 方法。
     *
     * @param name 参数。
     * @return 返回结果。
     */

    public void setName(String name) {
        this.name = name;
    }
    /**
     * getPath 方法。
     *
     * @return 返回结果。
     */

    public String getPath() {
        return path;
    }
    /**
     * setPath 方法。
     *
     * @param path 参数。
     * @return 返回结果。
     */

    public void setPath(String path) {
        this.path = path;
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
     * getReferenced 方法。
     *
     * @return 返回结果。
     */

    public Boolean getReferenced() {
        return referenced;
    }
    /**
     * setReferenced 方法。
     *
     * @param referenced 参数。
     * @return 返回结果。
     */

    public void setReferenced(Boolean referenced) {
        this.referenced = referenced;
    }
}

