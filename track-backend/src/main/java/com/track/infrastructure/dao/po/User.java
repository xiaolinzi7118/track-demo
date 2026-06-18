package com.track.infrastructure.dao.po;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.*;
import java.time.LocalDateTime;
/**
 * User 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Entity
@Table(name = "sys_user")
public class User {
    @Id
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    private String nickname;

    private String avatar;

    private Long primaryDeptId;

    private Integer status;

    private Integer isBuiltinSuperAdmin;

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
     * getUsername 方法。
     *
     * @return 返回结果。
     */

    public String getUsername() {
        return username;
    }
    /**
     * setUsername 方法。
     *
     * @param username 参数。
     * @return 返回结果。
     */

    public void setUsername(String username) {
        this.username = username;
    }
    /**
     * getPassword 方法。
     *
     * @return 返回结果。
     */

    @JsonIgnore
    public String getPassword() {
        return password;
    }
    /**
     * setPassword 方法。
     *
     * @param password 参数。
     * @return 返回结果。
     */

    public void setPassword(String password) {
        this.password = password;
    }
    /**
     * getNickname 方法。
     *
     * @return 返回结果。
     */

    public String getNickname() {
        return nickname;
    }
    /**
     * setNickname 方法。
     *
     * @param nickname 参数。
     * @return 返回结果。
     */

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
    /**
     * getAvatar 方法。
     *
     * @return 返回结果。
     */

    public String getAvatar() {
        return avatar;
    }
    /**
     * setAvatar 方法。
     *
     * @param avatar 参数。
     * @return 返回结果。
     */

    public void setAvatar(String avatar) {
        this.avatar = avatar;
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
     * getPrimaryDeptId 方法。
     *
     * @return 返回结果。
     */

    public Long getPrimaryDeptId() {
        return primaryDeptId;
    }
    /**
     * setPrimaryDeptId 方法。
     *
     * @param primaryDeptId 参数。
     * @return 返回结果。
     */

    public void setPrimaryDeptId(Long primaryDeptId) {
        this.primaryDeptId = primaryDeptId;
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
     * getIsBuiltinSuperAdmin 方法。
     *
     * @return 返回结果。
     */

    public Integer getIsBuiltinSuperAdmin() {
        return isBuiltinSuperAdmin;
    }
    /**
     * setIsBuiltinSuperAdmin 方法。
     *
     * @param isBuiltinSuperAdmin 参数。
     * @return 返回结果。
     */

    public void setIsBuiltinSuperAdmin(Integer isBuiltinSuperAdmin) {
        this.isBuiltinSuperAdmin = isBuiltinSuperAdmin;
    }
}

