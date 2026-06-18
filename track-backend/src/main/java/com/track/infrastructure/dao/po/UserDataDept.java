package com.track.infrastructure.dao.po;

import javax.persistence.*;
import java.time.LocalDateTime;
/**
 * UserDataDept 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Entity
@Table(name = "sys_user_data_dept")
public class UserDataDept {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private Long deptId;

    private String createBy;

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
     * getUserId 方法。
     *
     * @return 返回结果。
     */

    public Long getUserId() {
        return userId;
    }
    /**
     * setUserId 方法。
     *
     * @param userId 参数。
     * @return 返回结果。
     */

    public void setUserId(Long userId) {
        this.userId = userId;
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

