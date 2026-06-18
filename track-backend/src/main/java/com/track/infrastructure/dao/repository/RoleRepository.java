package com.track.infrastructure.dao.repository;

import com.track.infrastructure.dao.po.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
/**
 * RoleRepository 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Role findByRoleCode(String roleCode);
}

