package com.track.application.service;

import com.track.adapter.web.response.Result;
import com.track.domain.service.DataPermissionService;
import com.track.infrastructure.common.utils.SnowflakeIdGenerator;
import com.track.infrastructure.dao.po.User;
import com.track.infrastructure.dao.repository.UserDataDeptRepository;
import com.track.infrastructure.dao.repository.UserRepository;
import com.track.infrastructure.dao.repository.UserRoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.util.List;
/**
 * UserService 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private UserDataDeptRepository userDataDeptRepository;

    @Autowired
    private DataPermissionService dataPermissionService;

    @Autowired
    private SnowflakeIdGenerator snowflakeIdGenerator;
    /**
     * findByUsername 方法。
     *
     * @param username 参数。
     * @return 返回结果。
     */

    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    /**
     * findById 方法。
     *
     * @param id 参数。
     * @return 返回结果。
     */

    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }
    /**
     * findAll 方法。
     *
     * @return 返回结果。
     */

    public List<User> findAll() {
        return userRepository.findAll();
    }
    /**
     * pageList 方法。
     *
     * @param keyword 参数。
     * @param pageNum 参数。
     * @param pageSize 参数。
     * @return 返回结果。
     */

    public Page<User> pageList(String keyword, Integer pageNum, Integer pageSize) {
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 10 : pageSize;
        String key = keyword == null ? null : keyword.trim();
        if (key != null && key.isEmpty()) {
            key = null;
        }

        final String finalKey = key;
        Pageable pageable = PageRequest.of(safePageNum - 1, safePageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        return userRepository.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.or(
                    cb.isNull(root.get("isBuiltinSuperAdmin")),
                    cb.notEqual(root.get("isBuiltinSuperAdmin"), DataPermissionService.BUILTIN_SUPER_ADMIN_YES)
            ));
            if (finalKey != null) {
                predicates.add(cb.or(
                        cb.like(root.get("username"), "%" + finalKey + "%"),
                        cb.like(root.get("nickname"), "%" + finalKey + "%")
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        }, pageable);
    }
    /**
     * addUser 方法。
     *
     * @param user 参数。
     * @return 返回结果。
     */

    public Result<User> addUser(User user) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            return Result.error("Username is required");
        }
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return Result.error("Password is required");
        }
        if (userRepository.findByUsername(user.getUsername()) != null) {
            return Result.error("Username already exists");
        }

        if (user.getIsBuiltinSuperAdmin() == null) {
            user.setIsBuiltinSuperAdmin(0);
        }

        if (user.getPrimaryDeptId() == null) {
            return Result.error("Primary department is required");
        }
        Long primaryDeptId = dataPermissionService.validatePrimaryDeptId(user.getPrimaryDeptId());
        if (primaryDeptId == null) {
            return Result.error("Primary department is invalid");
        }
        user.setPrimaryDeptId(primaryDeptId);

        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        if (user.getId() == null) {
            user.setId(snowflakeIdGenerator.nextId());
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        userRepository.save(user);

        return Result.success(user);
    }
    /**
     * updateUser 方法。
     *
     * @param user 参数。
     * @return 返回结果。
     */

    public Result<User> updateUser(User user) {
        User existing = userRepository.findById(user.getId()).orElse(null);
        if (existing == null) {
            return Result.error("User does not exist");
        }

        existing.setNickname(user.getNickname());
        existing.setAvatar(user.getAvatar());
        existing.setStatus(user.getStatus());

        if (user.getPrimaryDeptId() != null) {
            Long primaryDeptId = dataPermissionService.validatePrimaryDeptId(user.getPrimaryDeptId());
            if (primaryDeptId == null) {
                return Result.error("Primary department is invalid");
            }
            existing.setPrimaryDeptId(primaryDeptId);
        } else if (existing.getPrimaryDeptId() == null) {
            return Result.error("Primary department is required");
        }

        existing.setUpdateTime(LocalDateTime.now());
        userRepository.save(existing);
        existing.setPassword(null);
        return Result.success(existing);
    }
    /**
     * deleteUser 方法。
     *
     * @param id 参数。
     * @return 返回结果。
     */

    public Result<Void> deleteUser(Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return Result.error("User does not exist");
        }
        if (isBuiltInSuperAdmin(user)) {
            return Result.error("Built-in super admin cannot be deleted");
        }
        userRoleRepository.deleteByUserId(id);
        userDataDeptRepository.deleteByUserId(id);
        userRepository.deleteById(id);
        return Result.success();
    }
    /**
     * updatePassword 方法。
     *
     * @param id 参数。
     * @param password 参数。
     * @return 返回结果。
     */

    public Result<Void> updatePassword(Long id, String password) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return Result.error("User does not exist");
        }
        if (isBuiltInSuperAdmin(user)) {
            return Result.error("Built-in super admin cannot be updated");
        }
        user.setPassword(password);
        user.setUpdateTime(LocalDateTime.now());
        userRepository.save(user);
        return Result.success();
    }
    /**
     * updateStatus 方法。
     *
     * @param id 参数。
     * @param status 参数。
     * @return 返回结果。
     */

    public Result<Void> updateStatus(Long id, Integer status) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return Result.error("User does not exist");
        }
        if (isBuiltInSuperAdmin(user)) {
            return Result.error("Built-in super admin status cannot be changed");
        }
        user.setStatus(status);
        user.setUpdateTime(LocalDateTime.now());
        userRepository.save(user);
        return Result.success();
    }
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
        User user = findById(userId);
        return isBuiltInSuperAdmin(user);
    }
    /**
     * isBuiltInSuperAdmin 方法。
     *
     * @param user 参数。
     * @return 返回结果。
     */

    public boolean isBuiltInSuperAdmin(User user) {
        return user != null && Integer.valueOf(DataPermissionService.BUILTIN_SUPER_ADMIN_YES)
                .equals(user.getIsBuiltinSuperAdmin());
    }
}

