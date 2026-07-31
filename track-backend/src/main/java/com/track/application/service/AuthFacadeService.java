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
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * AuthFacadeService 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */
@Service
public class AuthFacadeService {
    @Autowired
    private UserService userService;
    @Autowired
    private UserRoleRepository userRoleRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private MenuService menuService;
    @Autowired
    private UserDataDeptRepository userDataDeptRepository;
    @Autowired
    private DictParamItemRepository dictParamItemRepository;

    /**
     * buildUserInfo 方法。
     *
     * @param userId 参数。
     * @return 返回结果。
     */
    public Result<Map<String, Object>> buildUserInfo(Long userId) {
        User user = userService.findById(userId);
        if (user == null) {
            return Result.error(401, "User does not exist");
        }

        List<UserRole> userRoles = userRoleRepository.findByUserId(userId);
        List<Long> roleIds = userRoles.stream().map(UserRole::getRoleId).collect(Collectors.toList());
        List<Role> roles = roleIds.isEmpty() ? new ArrayList<>() : roleRepository.findAllById(roleIds);
        List<String> roleCodes = roles.stream().map(Role::getRoleCode).filter(Objects::nonNull).collect(Collectors.toList());
        List<String> roleNames = roles.stream().map(Role::getRoleName).filter(Objects::nonNull).collect(Collectors.toList());

        List<String> permissions = menuService.getPermissionsByUserId(userId);

        List<UserDataDept> relations = userDataDeptRepository.findByUserId(userId);
        Set<Long> deptIds = relations.stream()
                .map(UserDataDept::getDeptId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (user.getPrimaryDeptId() != null) {
            deptIds.add(user.getPrimaryDeptId());
        }
        Map<Long, DictParamItem> deptMap = deptIds.isEmpty() ? new HashMap<>() :
                dictParamItemRepository.findByIdInAndParamIdAndStatus(new ArrayList<>(deptIds), DataPermissionService.DEPT_PARAM_ID, 0)
                        .stream()
                        .collect(Collectors.toMap(DictParamItem::getId, d -> d, (a, b) -> a));

        List<String> dataDeptNames = deptIds.stream()
                .map(deptMap::get)
                .filter(Objects::nonNull)
                .map(DictParamItem::getItemName)
                .collect(Collectors.toList());

        DictParamItem primaryDept = user.getPrimaryDeptId() == null ? null : deptMap.get(user.getPrimaryDeptId());

        Map<String, Object> info = new HashMap<>();
        info.put("username", user.getUsername());
        info.put("nickname", user.getNickname());
        info.put("avatar", user.getAvatar());
        info.put("isSuperAdmin", Integer.valueOf(DataPermissionService.BUILTIN_SUPER_ADMIN_YES)
                .equals(user.getIsBuiltinSuperAdmin()));
        info.put("roles", roleCodes);
        info.put("roleIds", roleIds);
        info.put("roleNames", roleNames);
        info.put("permissions", permissions);
        info.put("primaryDeptId", user.getPrimaryDeptId());
        info.put("primaryDeptName", primaryDept == null ? null : primaryDept.getItemName());
        info.put("dataDeptIds", new ArrayList<>(deptIds));
        info.put("dataDeptNames", dataDeptNames);

        return Result.success(info);
    }
}
