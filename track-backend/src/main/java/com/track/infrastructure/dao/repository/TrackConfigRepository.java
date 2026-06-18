package com.track.infrastructure.dao.repository;

import com.track.infrastructure.dao.po.TrackConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
/**
 * TrackConfigRepository 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Repository
public interface TrackConfigRepository extends JpaRepository<TrackConfig, Long>, JpaSpecificationExecutor<TrackConfig> {
    List<TrackConfig> findByStatus(Integer status);
}

