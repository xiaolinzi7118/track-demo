package com.track.infrastructure.common.config;

import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
/**
 * TokenStore 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Component
public class TokenStore {
    private final ConcurrentHashMap<String, Long> tokenMap = new ConcurrentHashMap<>();
    /**
     * createToken 方法。
     *
     * @param userId 参数。
     * @return 返回结果。
     */

    public String createToken(Long userId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        tokenMap.put(token, userId);
        return token;
    }
    /**
     * getUserId 方法。
     *
     * @param token 参数。
     * @return 返回结果。
     */

    public Long getUserId(String token) {
        return tokenMap.get(token);
    }
    /**
     * removeToken 方法。
     *
     * @param token 参数。
     * @return 返回结果。
     */

    public void removeToken(String token) {
        tokenMap.remove(token);
    }
}

