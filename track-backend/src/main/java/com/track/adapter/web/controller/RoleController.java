package com.track.adapter.web.controller;

import com.track.application.support.PermissionChecker;
import com.track.adapter.web.response.Result;
import com.track.adapter.web.response.RoleMenuItemResponse;
import com.track.infrastructure.dao.po.Role;
import com.track.application.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
/**
 * RoleController 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@RestController
@RequestMapping("/api/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    @Autowired
    private PermissionChecker permissionChecker;
    /**
     * list 方法。
     *
     * @param pageNum 参数。
     * @param pageSize 参数。
     * @return 返回结果。
     */

    @GetMapping("/list")
    public Result<Page<Role>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        permissionChecker.checkPermission("system-role:view");
        return Result.success(roleService.pageList(pageNum, pageSize));
    }
    /**
     * detail 方法。
     *
     * @param id 参数。
     * @return 返回结果。
     */

    @GetMapping("/detail")
    public Result<Role> detail(@RequestParam Long id) {
        permissionChecker.checkPermission("system-role:view");
        Role role = roleService.findById(id);
        if (role == null) {
            return Result.error("角色不存在");
        }
        return Result.success(role);
    }
    /**
     * add 方法。
     *
     * @param role 参数。
     * @return 返回结果。
     */

    @PostMapping("/add")
    public Result<Role> add(@RequestBody Role role) {
        permissionChecker.checkPermission("system-role:add");
        return roleService.add(role);
    }
    /**
     * update 方法。
     *
     * @param role 参数。
     * @return 返回结果。
     */

    @PostMapping("/update")
    public Result<Role> update(@RequestBody Role role) {
        permissionChecker.checkPermission("system-role:edit");
        return roleService.update(role);
    }
    /**
     * delete 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody Map<String, Long> request) {
        permissionChecker.checkPermission("system-role:delete");
        return roleService.delete(request.get("id"));
    }
    /**
     * getRoleMenus 方法。
     *
     * @param id 参数。
     * @return 返回结果。
     */

    @GetMapping("/menus")
    public Result<List<RoleMenuItemResponse>> getRoleMenus(@RequestParam Long id) {
        permissionChecker.checkPermission("system-role:view");
        return Result.success(roleService.getRoleMenus(id));
    }
    /**
     * updateRoleMenus 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @PostMapping("/update-menus")
    public Result<Void> updateRoleMenus(@RequestBody Map<String, Object> request) {
        permissionChecker.checkPermission("system-role:edit");
        Long roleId = parseLong(request.get("roleId"));
        if (roleId == null) {
            return Result.error("roleId is required");
        }
        List<Long> menuIds = parseLongList(request.get("menuIds"));
        return roleService.updateRoleMenus(roleId, menuIds);
    }

    private List<Long> parseLongList(Object value) {
        java.util.ArrayList<Long> result = new java.util.ArrayList<>();
        if (value == null) {
            return result;
        }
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

