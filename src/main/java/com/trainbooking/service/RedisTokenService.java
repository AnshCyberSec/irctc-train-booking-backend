package com.trainbooking.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisTokenService {
    private final RedisTemplate<String,String> redisTemplate;

    @Value("${jwt.refresh-token-expiry-ms}")
    private long refreshTokenExpiryMs;

    private static final String ACTIVE_JIT_KEY_PREFIX = "user:active:jti:";
    private static final String BLACKLIST_JIT_KEY_PREFIX = "blacklist:jti:";

    public void addActiveJti(Long userId,String jti){
        String key = ACTIVE_JIT_KEY_PREFIX + userId;
        redisTemplate.opsForSet().add(key,jti);

        redisTemplate.expire(key,refreshTokenExpiryMs, TimeUnit.MICROSECONDS);
        log.debug("Added active JIT for uses: {}",userId);
    }

    public void blacklistAllActiveJtis(Long userId){
        String activeKey = ACTIVE_JIT_KEY_PREFIX + userId;
        Set<String> activeJtis = redisTemplate.opsForSet().members(activeKey);

        if (activeJtis != null && !activeJtis.isEmpty()){
            for (String jti : activeJtis){
                blacklistJti(jti);
            }
            redisTemplate.delete(activeKey);
            log.info("Global logout: Blacklisted {} active JTIs for user: {}",activeJtis.size(),userId);
        }else{
            log.info("Global logout: No active JTIs found for user: {}",userId);
        }
    }

    public void blacklistJti(String jti){
        String key = BLACKLIST_JIT_KEY_PREFIX + jti;
        redisTemplate.opsForValue().set(key, "revoked", 15,TimeUnit.MINUTES);
    }

    public boolean isJtiBlackListed(String jti){
        Boolean exists = redisTemplate.hasKey(BLACKLIST_JIT_KEY_PREFIX + jti);
        return Boolean.TRUE.equals(exists);
    }
}
