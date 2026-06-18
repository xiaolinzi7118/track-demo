package com.track.infrastructure.dao.repository;

import com.track.infrastructure.dao.po.TrackData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
/**
 * TrackDataRepository 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Repository
public interface TrackDataRepository extends JpaRepository<TrackData, Long>, JpaSpecificationExecutor<TrackData> {
}

