package com.track.infrastructure.dao.repository;

import com.track.infrastructure.dao.po.TrackLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
/**
 * TrackLogRepository 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Repository
public interface TrackLogRepository extends JpaRepository<TrackLog, Long> {
    List<TrackLog> findByLogTypeAndRequirementIdOrderByOperateTimeDesc(String logType, String requirementId);

    List<TrackLog> findByLogTypeAndToStatusAndOperateTimeGreaterThanEqualAndOperateTimeLessThan(
            String logType,
            String toStatus,
            LocalDateTime start,
            LocalDateTime end
    );
}

