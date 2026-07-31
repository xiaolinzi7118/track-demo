package com.track.domain.service;

import com.track.infrastructure.dao.po.DictParamItem;
import com.track.infrastructure.dao.po.User;
import com.track.infrastructure.dao.po.UserDataDept;
import com.track.infrastructure.dao.repository.DictParamItemRepository;
import com.track.infrastructure.dao.repository.UserDataDeptRepository;
import com.track.infrastructure.dao.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
/**
 * DataPermissionService 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Service
public class DataPermissionService {
    /**
     * 部门字典的参数标识。
     */

    public static final String DEPT_PARAM_ID = "SYS_DEPT";

    /**
     * 用户为内置超级管理员时的标记值。
     */
    public static final int BUILTIN_SUPER_ADMIN_YES = 1;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserDataDeptRepository userDataDeptRepository;

    @Autowired
    private DictParamItemRepository dictParamItemRepository;
    /**
     * isBuiltInSuperAdmin 方法。
     *
     * @param userId 参数。
     * @return 返回结果。
     */

    public boolean isBuiltInSuperAdmin(Long userId) {
        if (userId == null) {
            return false;
        }
        User user = userRepository.findById(userId).orElse(null);
        return user != null && Integer.valueOf(BUILTIN_SUPER_ADMIN_YES).equals(user.getIsBuiltinSuperAdmin());
    }
    /**
     * getDataScope 方法。
     *
     * @param userId 参数。
     * @return 返回结果。
     */

    public DataScope getDataScope(Long userId) {
        if (userId == null) {
            return DataScope.none();
        }
        if (isBuiltInSuperAdmin(userId)) {
            return DataScope.all();
        }
        Set<Long> deptIds = getVisibleDeptIds(userId);
        return deptIds.isEmpty() ? DataScope.none() : DataScope.of(deptIds);
    }
    /**
     * getVisibleDeptIds 方法。
     *
     * @param userId 参数。
     * @return 返回结果。
     */

    public Set<Long> getVisibleDeptIds(Long userId) {
        if (userId == null) {
            return new LinkedHashSet<>();
        }

        Set<Long> deptIds = new LinkedHashSet<>();
        User user = userRepository.findById(userId).orElse(null);
        if (user != null && user.getPrimaryDeptId() != null) {
            deptIds.add(user.getPrimaryDeptId());
        }

        List<UserDataDept> dataDepts = userDataDeptRepository.findByUserId(userId);
        for (UserDataDept relation : dataDepts) {
            if (relation.getDeptId() != null) {
                deptIds.add(relation.getDeptId());
            }
        }

        return normalizeDeptIds(deptIds);
    }
    /**
     * normalizeDeptIds 方法。
     *
     * @param rawDeptIds 参数。
     * @return 返回结果。
     */

    public Set<Long> normalizeDeptIds(Collection<Long> rawDeptIds) {
        if (rawDeptIds == null || rawDeptIds.isEmpty()) {
            return new LinkedHashSet<>();
        }
        List<Long> uniqueIds = rawDeptIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (uniqueIds.isEmpty()) {
            return new LinkedHashSet<>();
        }

        List<DictParamItem> activeDepts =
                dictParamItemRepository.findByIdInAndParamIdAndStatus(uniqueIds, DEPT_PARAM_ID, 0);
        return activeDepts.stream()
                .map(DictParamItem::getId)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
    /**
     * getFirstActiveDeptId 方法。
     *
     * @return 返回结果。
     */

    public Long getFirstActiveDeptId() {
        DictParamItem dept = dictParamItemRepository
                .findFirstByParamIdAndStatusOrderByIdAsc(DEPT_PARAM_ID, 0)
                .orElse(null);
        return dept == null ? null : dept.getId();
    }
    /**
     * validatePrimaryDeptId 方法。
     *
     * @param requestPrimaryDeptId 参数。
     * @return 返回结果。
     */

    public Long validatePrimaryDeptId(Long requestPrimaryDeptId) {
        if (requestPrimaryDeptId == null) {
            return null;
        }
        Set<Long> valid = normalizeDeptIds(Collections.singleton(requestPrimaryDeptId));
        return valid.isEmpty() ? null : requestPrimaryDeptId;
    }
    /**
     * resolvePrimaryDeptId 方法。
     *
     * @param requestPrimaryDeptId 参数。
     * @return 返回结果。
     */

    public Long resolvePrimaryDeptId(Long requestPrimaryDeptId) {
        Long validated = validatePrimaryDeptId(requestPrimaryDeptId);
        if (validated != null) {
            return validated;
        }
        return getFirstActiveDeptId();
    }

    public static class DataScope {
        private final boolean allData;
        private final Set<Long> deptIds;

        private DataScope(boolean allData, Set<Long> deptIds) {
            this.allData = allData;
            this.deptIds = deptIds;
        }
        /**
         * all 方法。
         *
         * @return 返回结果。
         */

        public static DataScope all() {
            return new DataScope(true, new LinkedHashSet<>());
        }
        /**
         * of 方法。
         *
         * @param deptIds 参数。
         * @return 返回结果。
         */

        public static DataScope of(Set<Long> deptIds) {
            return new DataScope(false, deptIds == null ? new LinkedHashSet<>() : deptIds);
        }
        /**
         * none 方法。
         *
         * @return 返回结果。
         */

        public static DataScope none() {
            return new DataScope(false, new LinkedHashSet<>());
        }
        /**
         * isAllData 方法。
         *
         * @return 返回结果。
         */

        public boolean isAllData() {
            return allData;
        }
        /**
         * getDeptIds 方法。
         *
         * @return 返回结果。
         */

        public Set<Long> getDeptIds() {
            return deptIds;
        }
    }
}

