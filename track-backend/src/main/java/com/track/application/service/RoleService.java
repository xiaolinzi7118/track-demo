package com.track.application.service;

import com.track.adapter.web.response.Result;
import com.track.infrastructure.common.utils.SnowflakeIdGenerator;
import com.track.adapter.web.response.RoleMenuItemResponse;
import com.track.infrastructure.dao.po.Menu;
import com.track.infrastructure.dao.po.Role;
import com.track.infrastructure.dao.po.RoleMenu;
import com.track.infrastructure.dao.po.User;
import com.track.infrastructure.dao.po.UserRole;
import com.track.infrastructure.dao.repository.MenuRepository;
import com.track.infrastructure.dao.repository.RoleMenuRepository;
import com.track.infrastructure.dao.repository.RoleRepository;
import com.track.infrastructure.dao.repository.UserRepository;
import com.track.infrastructure.dao.repository.UserRoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
/**
 * RoleService 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Service
public class RoleService {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private RoleMenuRepository roleMenuRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MenuRepository menuRepository;

    @Autowired
    private SnowflakeIdGenerator snowflakeIdGenerator;
    /**
     * findAll 方法。
     *
     * @return 返回结果。
     */

    public List<Role> findAll() {
        return roleRepository.findAll();
    }
    /**
     * pageList 方法。
     *
     * @param pageNum 参数。
     * @param pageSize 参数。
     * @return 返回结果。
     */

    public Page<Role> pageList(Integer pageNum, Integer pageSize) {
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 10 : pageSize;
        Pageable pageable = PageRequest.of(safePageNum - 1, safePageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        return roleRepository.findAll(pageable);
    }
    /**
     * findById 方法。
     *
     * @param id 参数。
     * @return 返回结果。
     */

    public Role findById(Long id) {
        return roleRepository.findById(id).orElse(null);
    }
    /**
     * add 方法。
     *
     * @param role 参数。
     * @return 返回结果。
     */

    public Result<Role> add(Role role) {
        if (roleRepository.findByRoleCode(role.getRoleCode()) != null) {
            return Result.error("角色编码已存在");
        }
        if (role.getId() == null) {
            role.setId(snowflakeIdGenerator.nextId());
        }
        roleRepository.save(role);
        return Result.success(role);
    }
    /**
     * update 方法。
     *
     * @param role 参数。
     * @return 返回结果。
     */

    public Result<Role> update(Role role) {
        Role existing = roleRepository.findById(role.getId()).orElse(null);
        if (existing == null) {
            return Result.error("角色不存在");
        }
        existing.setRoleName(role.getRoleName());
        existing.setDescription(role.getDescription());
        existing.setStatus(role.getStatus());
        roleRepository.save(existing);
        return Result.success(existing);
    }
    /**
     * delete 方法。
     *
     * @param id 参数。
     * @return 返回结果。
     */

    @Transactional
    public Result<Void> delete(Long id) {
        Role role = roleRepository.findById(id).orElse(null);
        if (role == null) {
            return Result.error("Role does not exist");
        }
        if ("admin".equals(role.getRoleCode())) {
            return Result.error("Admin role cannot be deleted");
        }

        List<UserRole> userRelations = userRoleRepository.findByRoleId(id);
        if (!userRelations.isEmpty()) {
            Set<Long> referencedUserIds = userRelations.stream()
                    .map(UserRole::getUserId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            Set<Long> existingUserIds = referencedUserIds.isEmpty()
                    ? new HashSet<>()
                    : userRepository.findAllById(referencedUserIds).stream()
                    .map(User::getId)
                    .collect(Collectors.toSet());

            List<UserRole> orphanRelations = userRelations.stream()
                    .filter(ur -> ur.getUserId() == null || !existingUserIds.contains(ur.getUserId()))
                    .collect(Collectors.toList());
            if (!orphanRelations.isEmpty()) {
                userRoleRepository.deleteAllInBatch(orphanRelations);
            }

            boolean hasActiveUsers = userRelations.stream()
                    .anyMatch(ur -> ur.getUserId() != null && existingUserIds.contains(ur.getUserId()));
            if (hasActiveUsers) {
                return Result.error("Role is still assigned to users");
            }

            userRoleRepository.deleteByRoleId(id);
        }

        List<RoleMenu> roleMenus = roleMenuRepository.findByRoleId(id);
        if (!roleMenus.isEmpty()) {
            Set<Long> referencedMenuIds = roleMenus.stream()
                    .map(RoleMenu::getMenuId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            Set<Long> existingMenuIds = referencedMenuIds.isEmpty()
                    ? new HashSet<>()
                    : menuRepository.findAllById(referencedMenuIds).stream()
                    .map(Menu::getId)
                    .collect(Collectors.toSet());
            List<RoleMenu> orphanRoleMenus = roleMenus.stream()
                    .filter(rm -> rm.getMenuId() == null || !existingMenuIds.contains(rm.getMenuId()))
                    .collect(Collectors.toList());
            if (!orphanRoleMenus.isEmpty()) {
                roleMenuRepository.deleteAllInBatch(orphanRoleMenus);
            }
        }

        List<UserRole> remainingUsers = userRoleRepository.findByRoleId(id);
        if (!remainingUsers.isEmpty()) {
            return Result.error("Role is still assigned to users");
        }

        roleMenuRepository.deleteByRoleId(id);
        roleRepository.deleteById(id);
        return Result.success();
    }
    /**
     * getRoleMenus 方法。
     *
     * @param roleId 参数。
     * @return 返回结果。
     */

    public List<RoleMenuItemResponse> getRoleMenus(Long roleId) {
        List<RoleMenu> roleMenus = roleMenuRepository.findByRoleId(roleId);
        List<Long> menuIds = roleMenus.stream().map(RoleMenu::getMenuId).collect(Collectors.toList());
        java.util.Map<Long, Menu> menuMap = menuIds.isEmpty()
                ? new java.util.HashMap<>()
                : menuRepository.findAllById(menuIds).stream()
                .collect(Collectors.toMap(Menu::getId, m -> m, (a, b) -> a));

        List<RoleMenuItemResponse> result = new ArrayList<>();
        for (Long menuId : menuIds) {
            Menu menu = menuMap.get(menuId);
            if (menu == null) {
                continue;
            }
            result.add(new RoleMenuItemResponse(menuId, menu.getMenuCode()));
        }
        return result;
    }
    /**
     * updateRoleMenus 方法。
     *
     * @param roleId 参数。
     * @param menuIds 参数。
     * @return 返回结果。
     */

    @Transactional
    public Result<Void> updateRoleMenus(Long roleId, List<Long> menuIds) {
        Role role = roleRepository.findById(roleId).orElse(null);
        if (role == null) {
            return Result.error("角色不存在");
        }

        List<Long> distinctMenuIds = menuIds == null
                ? java.util.Collections.emptyList()
                : menuIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());

        if (!distinctMenuIds.isEmpty()) {
            Set<Long> existingMenuIds = menuRepository.findAllById(distinctMenuIds).stream()
                    .map(Menu::getId)
                    .collect(Collectors.toSet());
            List<Long> invalidMenuIds = distinctMenuIds.stream()
                    .filter(menuId -> !existingMenuIds.contains(menuId))
                    .collect(Collectors.toList());
            if (!invalidMenuIds.isEmpty()) {
                return Result.error("Menu does not exist: " + invalidMenuIds.get(0));
            }
        }

        roleMenuRepository.deleteByRoleId(roleId);
        // Force delete SQL execution before insert SQL in the same transaction.
        roleMenuRepository.flush();

        List<RoleMenu> roleMenus = new ArrayList<>(distinctMenuIds.size());
        for (Long menuId : distinctMenuIds) {
            RoleMenu rm = new RoleMenu();
            rm.setRoleId(roleId);
            rm.setMenuId(menuId);
            roleMenus.add(rm);
        }
        if (!roleMenus.isEmpty()) {
            roleMenuRepository.saveAll(roleMenus);
        }

        return Result.success();
    }
}

