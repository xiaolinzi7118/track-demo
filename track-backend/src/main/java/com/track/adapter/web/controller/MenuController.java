package com.track.adapter.web.controller;

import com.track.application.support.PermissionChecker;
import com.track.adapter.web.response.Result;
import com.track.infrastructure.dao.po.Menu;
import com.track.application.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
/**
 * MenuController 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@RestController
@RequestMapping("/api/menu")
public class MenuController {

    @Autowired
    private MenuService menuService;

    @Autowired
    private PermissionChecker permissionChecker;
    /**
     * getMenuTree 方法。
     *
     * @return 返回结果。
     */

    @GetMapping("/tree")
    public Result<List<Menu>> getMenuTree() {
        permissionChecker.checkPermission("system-role:view");
        return Result.success(menuService.getFullMenuTree());
    }
    /**
     * getUserMenus 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @GetMapping("/user-menus")
    public Result<List<Menu>> getUserMenus(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        return Result.success(menuService.getMenusByUserId(userId));
    }
    /**
     * getUserPermissions 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @GetMapping("/user-permissions")
    public Result<List<String>> getUserPermissions(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        return Result.success(menuService.getPermissionsByUserId(userId));
    }
}

