package com.track.application.service;

import com.track.adapter.web.response.Result;
import com.track.domain.service.DataPermissionService;
import com.track.infrastructure.dao.po.DictParamItem;
import com.track.infrastructure.dao.po.Role;
import com.track.infrastructure.dao.po.User;
import com.track.infrastructure.dao.po.UserDataDept;
import com.track.infrastructure.dao.po.UserRole;
import com.track.infrastructure.dao.repository.DictParamItemRepository;
import com.track.infrastructure.dao.repository.RoleRepository;
import com.track.infrastructure.dao.repository.UserDataDeptRepository;
import com.track.infrastructure.dao.repository.UserRoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * UserFacadeService 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */
@Service
public class UserFacadeService {
    private static final String DEV_ROLE_CODE = "developer";
    private static final String DEV_DEPT_EXTRA_ATTR = "开发";
    @Autowired
    private UserService userService;
    @Autowired
    private UserRoleRepository userRoleRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private UserDataDeptRepository userDataDeptRepository;
    @Autowired
    private DictParamItemRepository dictParamItemRepository;
    @Autowired
    private DataPermissionService dataPermissionService;

    /**
     * list 方法。
     *
     * @param keyword 参数。
     * @param pageNum 参数。
     * @param pageSize 参数。
     * @return 返回结果。
     */
    public Result<Page<Map<String, Object>>> list(String keyword, Integer pageNum, Integer pageSize) {
        Page<User> userPage = userService.pageList(keyword, pageNum, pageSize);
        List<Map<String, Object>> rows = buildUserListResponse(userPage.getContent());
        Page<Map<String, Object>> resultPage = new PageImpl<>(rows, userPage.getPageable(), userPage.getTotalElements());
        return Result.success(resultPage);
    }

    /**
     * detail 方法。
     *
     * @param id 参数。
     * @return 返回结果。
     */
    public Result<Map<String, Object>> detail(Long id) {
        User user = userService.findById(id);
        if (user == null || userService.isBuiltInSuperAdmin(user)) {
            return Result.error("User does not exist");
        }

        List<Map<String, Object>> rows = buildUserListResponse(Collections.singletonList(user));
        return rows.isEmpty() ? Result.error("User does not exist") : Result.success(rows.get(0));
    }

    /**
     * add 方法。
     *
     * @param request 参数。
     * @param operator 参数。
     * @return 返回结果。
     */
    @Transactional
    public Result<User> add(Map<String, Object> request, String operator) {
        List<Long> roleIds = parseRoleIds(request);
        Result<Void> roleCheck = validateRoleIds(roleIds);
        if (roleCheck.getCode() != 200) {
            return Result.error(roleCheck.getMessage());
        }

        Long primaryDeptId = parseLong(request.get("primaryDeptId"));
        Result<Void> deptCheck = validateDeveloperPrimaryDept(roleIds, primaryDeptId);
        if (deptCheck.getCode() != 200) {
            return Result.error(deptCheck.getMessage());
        }

        User user = new User();
        user.setUsername((String) request.get("username"));
        user.setPassword((String) request.get("password"));
        user.setNickname((String) request.get("nickname"));
        user.setPrimaryDeptId(primaryDeptId);
        user.setStatus(request.get("status") != null ? Integer.valueOf(request.get("status").toString()) : 1);

        Result<User> result = userService.addUser(user);
        if (result.getCode() != 200 || result.getData() == null) {
            return result;
        }

        Long userId = result.getData().getId();
        saveUserRoles(userId, roleIds);

        List<Long> requestDataDeptIds = parseLongList(request.get("dataDeptIds"));
        saveUserDataDepts(userId, result.getData().getPrimaryDeptId(), requestDataDeptIds, operator);

        return result;
    }

    /**
     * update 方法。
     *
     * @param request 参数。
     * @param operator 参数。
     * @return 返回结果。
     */
    @Transactional
    public Result<User> update(Map<String, Object> request, String operator) {
        Long id = parseLong(request.get("id"));
        if (id == null) {
            return Result.error("id is required");
        }
        User existing = userService.findById(id);
        if (existing == null) {
            return Result.error("User does not exist");
        }
        if (userService.isBuiltInSuperAdmin(existing)) {
            return Result.error("Built-in super admin cannot be updated");
        }

        boolean roleInputProvided = request.containsKey("roleIds") || request.containsKey("roleId");
        List<Long> targetRoleIds;
        if (roleInputProvided) {
            targetRoleIds = parseRoleIds(request);
            Result<Void> roleCheck = validateRoleIds(targetRoleIds);
            if (roleCheck.getCode() != 200) {
                return Result.error(roleCheck.getMessage());
            }
        } else {
            targetRoleIds = userRoleRepository.findByUserId(id).stream()
                    .map(UserRole::getRoleId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }

        Long requestedPrimaryDeptId = parseLong(request.get("primaryDeptId"));
        Long targetPrimaryDeptId = request.containsKey("primaryDeptId") ? requestedPrimaryDeptId : existing.getPrimaryDeptId();
        Result<Void> deptCheck = validateDeveloperPrimaryDept(targetRoleIds, targetPrimaryDeptId);
        if (deptCheck.getCode() != 200) {
            return Result.error(deptCheck.getMessage());
        }

        User user = new User();
        user.setId(id);
        user.setNickname((String) request.get("nickname"));
        user.setPrimaryDeptId(requestedPrimaryDeptId);
        user.setStatus(request.get("status") != null ? Integer.valueOf(request.get("status").toString()) : 1);

        Result<User> result = userService.updateUser(user);
        if (result.getCode() != 200 || result.getData() == null) {
            return result;
        }

        if (roleInputProvided) {
            saveUserRoles(id, targetRoleIds);
        }

        if (request.containsKey("dataDeptIds") || request.containsKey("primaryDeptId")) {
            List<Long> requestDataDeptIds = parseLongList(request.get("dataDeptIds"));
            saveUserDataDepts(id, result.getData().getPrimaryDeptId(), requestDataDeptIds, operator);
        }

        return result;
    }
    private List<Map<String, Object>> buildUserListResponse(List<User> users) {
        if (users == null || users.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> userIds = users.stream().map(User::getId).collect(Collectors.toList());

        Map<Long, List<UserRole>> userRoleMap = new HashMap<>();
        Set<Long> roleIds = new LinkedHashSet<>();
        for (Long userId : userIds) {
            List<UserRole> roles = userRoleRepository.findByUserId(userId);
            userRoleMap.put(userId, roles);
            for (UserRole role : roles) {
                roleIds.add(role.getRoleId());
            }
        }

        Map<Long, Role> roleMap = roleIds.isEmpty() ? new HashMap<>() :
                roleRepository.findAllById(roleIds).stream()
                        .collect(Collectors.toMap(Role::getId, r -> r, (a, b) -> a));

        Map<Long, List<UserDataDept>> userDataDeptMap = userDataDeptRepository.findByUserIdIn(userIds).stream()
                .collect(Collectors.groupingBy(UserDataDept::getUserId));

        Set<Long> deptIds = new LinkedHashSet<>();
        for (User user : users) {
            if (user.getPrimaryDeptId() != null) {
                deptIds.add(user.getPrimaryDeptId());
            }
            List<UserDataDept> dataDepts = userDataDeptMap.getOrDefault(user.getId(), new ArrayList<>());
            for (UserDataDept relation : dataDepts) {
                if (relation.getDeptId() != null) {
                    deptIds.add(relation.getDeptId());
                }
            }
        }

        Map<Long, DictParamItem> deptMap = deptIds.isEmpty() ? new HashMap<>() :
                dictParamItemRepository.findByIdInAndParamIdAndStatus(new ArrayList<>(deptIds), DataPermissionService.DEPT_PARAM_ID, 0)
                        .stream()
                        .collect(Collectors.toMap(DictParamItem::getId, d -> d, (a, b) -> a));

        List<Map<String, Object>> result = new ArrayList<>();
        for (User user : users) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", user.getId());
            item.put("username", user.getUsername());
            item.put("nickname", user.getNickname());
            item.put("avatar", user.getAvatar());
            item.put("status", user.getStatus());
            item.put("createTime", user.getCreateTime());
            item.put("isSuperAdmin", userService.isBuiltInSuperAdmin(user));
            item.put("primaryDeptId", user.getPrimaryDeptId());
            DictParamItem primaryDept = user.getPrimaryDeptId() == null ? null : deptMap.get(user.getPrimaryDeptId());
            item.put("primaryDeptName", primaryDept == null ? null : primaryDept.getItemName());

            List<UserRole> roleRelations = userRoleMap.getOrDefault(user.getId(), new ArrayList<>());
            List<Long> currentRoleIds = roleRelations.stream().map(UserRole::getRoleId).collect(Collectors.toList());
            List<String> roleNames = currentRoleIds.stream()
                    .map(roleMap::get)
                    .filter(Objects::nonNull)
                    .map(Role::getRoleName)
                    .collect(Collectors.toList());
            item.put("roleIds", currentRoleIds);
            item.put("roleNames", roleNames);
            item.put("roleId", currentRoleIds.isEmpty() ? null : currentRoleIds.get(0));

            List<UserDataDept> deptRelations = userDataDeptMap.getOrDefault(user.getId(), new ArrayList<>());
            List<Long> dataDeptIds = deptRelations.stream()
                    .map(UserDataDept::getDeptId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());
            List<String> dataDeptNames = dataDeptIds.stream()
                    .map(deptMap::get)
                    .filter(Objects::nonNull)
                    .map(DictParamItem::getItemName)
                    .collect(Collectors.toList());
            item.put("dataDeptIds", dataDeptIds);
            item.put("dataDeptNames", dataDeptNames);

            result.add(item);
        }
        return result;
    }
    private Result<Void> validateRoleIds(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return Result.success();
        }
        Set<Long> existing = roleRepository.findAllById(roleIds).stream()
                .map(Role::getId)
                .collect(Collectors.toSet());
        for (Long roleId : roleIds) {
            if (!existing.contains(roleId)) {
                return Result.error("Role does not exist: " + roleId);
            }
        }
        return Result.success();
    }
    private Result<Void> validateDeveloperPrimaryDept(List<Long> roleIds, Long primaryDeptId) {
        if (!containsDeveloperRole(roleIds)) {
            return Result.success();
        }
        if (primaryDeptId == null) {
            return Result.error("开发人员角色必须选择所属部门");
        }
        if (!isDevDept(primaryDeptId)) {
            return Result.error("开发人员角色的所属部门必须是附加属性为“开发”的部门");
        }
        return Result.success();
    }
    private boolean containsDeveloperRole(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return false;
        }
        Set<Long> roleIdSet = roleIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        if (roleIdSet.isEmpty()) {
            return false;
        }
        return roleRepository.findAllById(roleIdSet).stream()
                .map(Role::getRoleCode)
                .filter(Objects::nonNull)
                .anyMatch(code -> DEV_ROLE_CODE.equalsIgnoreCase(code.trim()));
    }
    private boolean isDevDept(Long deptId) {
        DictParamItem dept = dictParamItemRepository.findById(deptId).orElse(null);
        if (dept == null) {
            return false;
        }
        if (!DataPermissionService.DEPT_PARAM_ID.equals(dept.getParamId())) {
            return false;
        }
        if (dept.getStatus() == null || dept.getStatus() != 0) {
            return false;
        }
        String extraAttr = dept.getExtraAttr() == null ? null : dept.getExtraAttr().trim();
        return DEV_DEPT_EXTRA_ATTR.equals(extraAttr);
    }
    private void saveUserRoles(Long userId, List<Long> roleIds) {
        if (userService.isBuiltInSuperAdmin(userId)) {
            return;
        }
        List<Long> normalizedRoleIds = roleIds == null
                ? new ArrayList<>()
                : roleIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());

        userRoleRepository.deleteByUserId(userId);
        userRoleRepository.flush();
        if (normalizedRoleIds.isEmpty()) {
            return;
        }
        for (Long roleId : normalizedRoleIds) {
            UserRole ur = new UserRole();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            userRoleRepository.save(ur);
        }
    }
    private void saveUserDataDepts(Long userId, Long primaryDeptId, List<Long> requestDataDeptIds, String operator) {
        if (userService.isBuiltInSuperAdmin(userId)) {
            return;
        }
        userDataDeptRepository.deleteByUserId(userId);

        Set<Long> targetDeptIds = new LinkedHashSet<>(dataPermissionService.normalizeDeptIds(requestDataDeptIds));
        if (primaryDeptId != null) {
            targetDeptIds.add(primaryDeptId);
        }
        if (targetDeptIds.isEmpty()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        for (Long deptId : targetDeptIds) {
            UserDataDept relation = new UserDataDept();
            relation.setUserId(userId);
            relation.setDeptId(deptId);
            relation.setCreateBy(operator);
            relation.setCreateTime(now);
            userDataDeptRepository.save(relation);
        }
    }
    private List<Long> parseRoleIds(Map<String, Object> request) {
        List<Long> roleIds = parseLongList(request.get("roleIds"));
        if (!roleIds.isEmpty()) {
            return roleIds;
        }
        Long roleId = parseLong(request.get("roleId"));
        return roleId == null ? new ArrayList<>() : Collections.singletonList(roleId);
    }
    private List<Long> parseLongList(Object value) {
        if (value == null) {
            return new ArrayList<>();
        }
        List<Long> result = new ArrayList<>();
        if (value instanceof List<?>) {
            for (Object item : (List<?>) value) {
                Long parsed = parseLong(item);
                if (parsed != null) {
                    result.add(parsed);
                }
            }
            return result;
        }
        Long parsed = parseLong(value);
        if (parsed != null) {
            result.add(parsed);
        }
        return result;
    }
    private Long parseLong(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.valueOf(value.toString());
        } catch (Exception ignored) {
            return null;
        }
    }
}
