package com.track.infrastructure.dao.repository;

import com.track.infrastructure.dao.po.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
/**
 * MenuRepository 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Repository
public interface MenuRepository extends JpaRepository<Menu, Long> {
    List<Menu> findByParentIdOrderBySortOrder(Long parentId);
    List<Menu> findByStatusOrderBySortOrder(Integer status);
    Menu findByMenuCode(String menuCode);
}

