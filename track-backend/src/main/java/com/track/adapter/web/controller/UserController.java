package com.track.adapter.web.controller;

import com.track.adapter.web.response.Result;
import com.track.application.service.UserFacadeService;
import com.track.application.service.UserService;
import com.track.application.support.PermissionChecker;
import com.track.infrastructure.dao.po.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * UserController 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */
@RestController
@RequestMapping("/api/user")
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private UserFacadeService userFacadeService;
    @Autowired
    private PermissionChecker permissionChecker;

    /**
     * list 方法。
     *
     * @param keyword 参数。
     * @param pageNum 参数。
     * @param pageSize 参数。
     * @return 返回结果。
     */
    @GetMapping("/list")
    public Result<Page<Map<String, Object>>> list(@RequestParam(required = false) String keyword,
                                                   @RequestParam(defaultValue = "1") Integer pageNum,
                                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        permissionChecker.checkPermission("system-user:view");
        return userFacadeService.list(keyword, pageNum, pageSize);
    }

    /**
     * detail 方法。
     *
     * @param id 参数。
     * @return 返回结果。
     */
    @GetMapping("/detail")
    public Result<Map<String, Object>> detail(@RequestParam Long id) {
        permissionChecker.checkPermission("system-user:view");
        return userFacadeService.detail(id);
    }

    /**
     * add 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */
    @PostMapping("/add")
    public Result<User> add(@RequestBody Map<String, Object> request) {
        permissionChecker.checkPermission("system-user:add");
        return userFacadeService.add(request, getCurrentOperator());
    }

    /**
     * update 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */
    @PostMapping("/update")
    public Result<User> update(@RequestBody Map<String, Object> request) {
        permissionChecker.checkPermission("system-user:edit");
        return userFacadeService.update(request, getCurrentOperator());
    }

    /**
     * delete 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */
    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody Map<String, Long> request) {
        permissionChecker.checkPermission("system-user:delete");
        Long id = request.get("id");
        return userService.deleteUser(id);
    }

    /**
     * updatePassword 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */
    @PostMapping("/update-password")
    public Result<Void> updatePassword(@RequestBody Map<String, Object> request) {
        permissionChecker.checkPermission("system-user:edit");
        Long id = parseLong(request.get("id"));
        String password = (String) request.get("password");
        if (id == null) {
            return Result.error("id is required");
        }
        if (userService.isBuiltInSuperAdmin(id)) {
            return Result.error("Built-in super admin cannot be updated");
        }
        return userService.updatePassword(id, password);
    }

    /**
     * updateStatus 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */
    @PostMapping("/update-status")
    public Result<Void> updateStatus(@RequestBody Map<String, Object> request) {
        permissionChecker.checkPermission("system-user:edit");
        Long id = parseLong(request.get("id"));
        Integer status = request.get("status") == null ? null : Integer.valueOf(request.get("status").toString());
        if (id == null || status == null) {
            return Result.error("id and status are required");
        }
        if (userService.isBuiltInSuperAdmin(id)) {
            return Result.error("Built-in super admin status cannot be changed");
        }
        return userService.updateStatus(id, status);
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
    private String getCurrentOperator() {
        Long userId = permissionChecker.getCurrentUserId();
        if (userId == null) {
            return "system";
        }
        User user = userService.findById(userId);
        if (user == null || user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            return "system";
        }
        return user.getUsername();
    }
}
