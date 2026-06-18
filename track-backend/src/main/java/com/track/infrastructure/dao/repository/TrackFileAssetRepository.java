package com.track.infrastructure.dao.repository;

import com.track.infrastructure.dao.po.TrackFileAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
/**
 * TrackFileAssetRepository 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Repository
public interface TrackFileAssetRepository extends JpaRepository<TrackFileAsset, Long> {
    TrackFileAsset findByFileId(String fileId);

    boolean existsByFileId(String fileId);
}

