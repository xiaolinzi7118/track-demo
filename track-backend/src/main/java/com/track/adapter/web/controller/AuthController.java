package com.track.adapter.web.controller;

import com.track.adapter.web.response.Result;
import com.track.infrastructure.common.config.TokenStore;
import com.track.infrastructure.dao.po.Menu;
import com.track.infrastructure.dao.po.User;
import com.track.application.service.AuthFacadeService;
import com.track.application.service.MenuService;
import com.track.application.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
/**
 * AuthController 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private TokenStore tokenStore;
    @Autowired
    private AuthFacadeService authFacadeService;
    @Autowired
    private MenuService menuService;
    /**
     * login 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        User user = userService.findByUsername(username);
        if (user == null) {
            return Result.error("User does not exist");
        }
        if (!password.equals(user.getPassword())) {
            return Result.error("Incorrect password");
        }
        if (user.getStatus() != null && user.getStatus() != 1) {
            return Result.error("User is disabled");
        }

        String token = tokenStore.createToken(user.getId());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        return Result.success(data);
    }
    /**
     * logout 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            tokenStore.removeToken(authHeader.substring(7));
        }
        return Result.success();
    }
    /**
     * getUserInfo 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @GetMapping("/userinfo")
    public Result<Map<String, Object>> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        return authFacadeService.buildUserInfo(userId);
    }
    /**
     * getMenus 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @GetMapping("/menus")
    public Result<List<Menu>> getMenus(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        List<Menu> menus = menuService.getMenusByUserId(userId);
        return Result.success(menus);
    }
}

