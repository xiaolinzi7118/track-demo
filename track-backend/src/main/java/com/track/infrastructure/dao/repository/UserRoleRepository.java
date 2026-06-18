package com.track.infrastructure.dao.repository;

import com.track.infrastructure.dao.po.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
/**
 * UserRoleRepository 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, Long> {
    List<UserRole> findByUserId(Long userId);
    void deleteByUserId(Long userId);
    List<UserRole> findByRoleId(Long roleId);
    void deleteByRoleId(Long roleId);
}

