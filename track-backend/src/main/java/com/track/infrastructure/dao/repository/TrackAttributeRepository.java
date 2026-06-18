package com.track.infrastructure.dao.repository;

import com.track.infrastructure.dao.po.TrackAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
/**
 * TrackAttributeRepository 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Repository
public interface TrackAttributeRepository extends JpaRepository<TrackAttribute, Long>, JpaSpecificationExecutor<TrackAttribute> {
    List<TrackAttribute> findByStatusOrderByCreateTimeDesc(Integer status);

    TrackAttribute findByAttributeIdAndStatus(String attributeId, Integer status);

    boolean existsByAttributeTypeAndAttributeNameAndStatus(String attributeType, String attributeName, Integer status);

    boolean existsByAttributeTypeAndAttributeNameAndStatusAndIdNot(String attributeType, String attributeName, Integer status, Long id);

    List<TrackAttribute> findByAttributeIdInAndStatus(Collection<String> attributeIds, Integer status);

    boolean existsByInterfaceIdAndStatus(Long interfaceId, Integer status);
}

