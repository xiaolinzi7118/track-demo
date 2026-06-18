package com.track.infrastructure.dao.repository;

import com.track.infrastructure.dao.po.DictParam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
/**
 * DictParamRepository 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Repository
public interface DictParamRepository extends JpaRepository<DictParam, Long>, JpaSpecificationExecutor<DictParam> {
    boolean existsByParamNameAndStatus(String paramName, Integer status);

    boolean existsByParamNameAndStatusAndIdNot(String paramName, Integer status, Long id);

    List<DictParam> findByParamIdIn(List<String> paramIds);

    Optional<DictParam> findByParamId(String paramId);

    Optional<DictParam> findByParamIdAndStatus(String paramId, Integer status);
}

