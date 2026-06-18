package com.track.infrastructure.dao.repository;

import com.track.infrastructure.dao.po.RoleMenu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
/**
 * RoleMenuRepository 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Repository
public interface RoleMenuRepository extends JpaRepository<RoleMenu, Long> {
    List<RoleMenu> findByRoleId(Long roleId);
    void deleteByRoleId(Long roleId);
    List<RoleMenu> findByRoleIdIn(List<Long> roleIds);
}

