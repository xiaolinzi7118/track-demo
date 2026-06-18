package com.track.infrastructure.dao.repository;

import com.track.infrastructure.dao.po.UserDataDept;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
/**
 * UserDataDeptRepository 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Repository
public interface UserDataDeptRepository extends JpaRepository<UserDataDept, Long> {
    List<UserDataDept> findByUserId(Long userId);

    List<UserDataDept> findByUserIdIn(List<Long> userIds);

    void deleteByUserId(Long userId);
}

