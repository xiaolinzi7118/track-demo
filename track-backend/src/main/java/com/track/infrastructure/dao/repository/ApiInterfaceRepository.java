package com.track.infrastructure.dao.repository;

import com.track.infrastructure.dao.po.ApiInterface;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
/**
 * ApiInterfaceRepository 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Repository
public interface ApiInterfaceRepository extends JpaRepository<ApiInterface, Long>, JpaSpecificationExecutor<ApiInterface> {
    boolean existsByPath(String path);
}

