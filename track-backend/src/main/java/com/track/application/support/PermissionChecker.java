package com.track.application.support;

import com.track.infrastructure.dao.po.Role;
import com.track.infrastructure.dao.po.User;
import com.track.infrastructure.dao.po.UserRole;
import com.track.infrastructure.dao.repository.RoleRepository;
import com.track.infrastructure.dao.repository.UserRepository;
import com.track.infrastructure.dao.repository.UserRoleRepository;
import com.track.application.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
/**
 * PermissionChecker 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Component
public class PermissionChecker {

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MenuService menuService;

    private final ConcurrentHashMap<Long, CachedPermissions> permissionCache = new ConcurrentHashMap<>();
    private static final long CACHE_TTL_MS = 5 * 60 * 1000;
    /**
     * getCurrentUserId 方法。
     *
     * @return 返回结果。
     */

    public Long getCurrentUserId() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        HttpServletRequest request = attributes.getRequest();
        return (Long) request.getAttribute("currentUserId");
    }
    /**
     * hasPermission 方法。
     *
     * @param permission 参数。
     * @return 返回结果。
     */

    public boolean hasPermission(String permission) {
        Long userId = getCurrentUserId();
        if (userId == null) return false;

        if (isBuiltInSuperAdmin(userId)) {
            return true;
        }

        Set<String> permissions = getPermissionsWithCache(userId);

        return permissions.contains(permission);
    }
    /**
     * checkPermission 方法。
     *
     * @param permission 参数。
     * @return 返回结果。
     */

    public void checkPermission(String permission) {
        if (!hasPermission(permission)) {
            throw new RuntimeException("No permission: " + permission);
        }
    }
    /**
     * hasAnyRole 方法。
     *
     * @param roleCodes 参数。
     * @return 返回结果。
     */

    public boolean hasAnyRole(String... roleCodes) {
        Long userId = getCurrentUserId();
        if (userId == null || roleCodes == null || roleCodes.length == 0) {
            return false;
        }

        Set<String> targetRoles = Arrays.stream(roleCodes)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
        if (targetRoles.isEmpty()) {
            return false;
        }
        if (isBuiltInSuperAdmin(userId)) {
            return true;
        }

        List<UserRole> userRoles = userRoleRepository.findByUserId(userId);
        for (UserRole userRole : userRoles) {
            Role role = roleRepository.findById(userRole.getRoleId()).orElse(null);
            if (role != null && role.getRoleCode() != null && targetRoles.contains(role.getRoleCode().toLowerCase())) {
                return true;
            }
        }
        return false;
    }
    /**
     * checkAnyRole 方法。
     *
     * @param roleCodes 参数。
     * @return 返回结果。
     */

    public void checkAnyRole(String... roleCodes) {
        if (!hasAnyRole(roleCodes)) {
            throw new RuntimeException("No permission for current role");
        }
    }

    private boolean isBuiltInSuperAdmin(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        return user != null && Integer.valueOf(1).equals(user.getIsBuiltinSuperAdmin());
    }

    private Set<String> getPermissionsWithCache(Long userId) {
        CachedPermissions cached = permissionCache.get(userId);
        if (cached != null && System.currentTimeMillis() - cached.timestamp < CACHE_TTL_MS) {
            return cached.permissions;
        }

        List<String> perms = menuService.getPermissionsByUserId(userId);
        Set<String> permSet = new HashSet<>(perms);

        permissionCache.put(userId, new CachedPermissions(permSet, System.currentTimeMillis()));
        return permSet;
    }
    /**
     * clearCache 方法。
     *
     * @param userId 参数。
     * @return 返回结果。
     */

    public void clearCache(Long userId) {
        permissionCache.remove(userId);
    }

    private static class CachedPermissions {
        final Set<String> permissions;
        final long timestamp;

        CachedPermissions(Set<String> permissions, long timestamp) {
            this.permissions = permissions;
            this.timestamp = timestamp;
        }
    }
}

