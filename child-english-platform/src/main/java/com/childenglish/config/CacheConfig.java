package com.childenglish.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Redis缓存配置
 * 区分静态资源和动态资源的缓存策略
 */
@Configuration
@EnableCaching
public class CacheConfig {

    /**
     * 永久存储配置（不设置过期时间）
     * 适用于：系统配置、字典数据、文件元数据、用户偏好等需要永久存储的数据
     * 这些数据存储在Redis中作为数据库使用，而不是临时缓存
     */
    private RedisCacheConfiguration permanentStorageConfig() {
        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ZERO) // 永久存储，不设置过期时间
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .disableCachingNullValues();
    }

    /**
     * 静态资源缓存配置（长时间缓存）
     * 适用于：图片、音频、视频等静态文件的元数据和访问路径
     * 注意：实际文件内容存储在文件系统或对象存储中，Redis只存储元数据
     */
    private RedisCacheConfiguration staticResourceCacheConfig() {
        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofDays(30)) // 静态资源缓存30天（从7天增加到30天）
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .disableCachingNullValues();
    }

    /**
     * 动态资源缓存配置（中等时间缓存）
     * 适用于：用户信息、课程信息、实时数据等
     */
    private RedisCacheConfiguration dynamicResourceCacheConfig() {
        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofHours(12)) // 动态资源缓存12小时（从1小时增加到12小时）
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .disableCachingNullValues();
    }

    /**
     * 热点数据缓存配置（长时间缓存）
     * 适用于：热门课程、推荐内容等
     */
    private RedisCacheConfiguration hotDataCacheConfig() {
        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofDays(7)) // 热点数据缓存7天（从6小时增加到7天）
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .disableCachingNullValues();
    }

    /**
     * 会话数据缓存配置（短时间缓存）
     * 适用于：用户会话、在线状态等
     */
    private RedisCacheConfiguration sessionCacheConfig() {
        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofHours(2)) // 会话数据缓存2小时（从30分钟增加到2小时）
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .disableCachingNullValues();
    }

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory redisConnectionFactory) {
        // 默认配置（动态资源）
        RedisCacheConfiguration defaultConfig = dynamicResourceCacheConfig();

        // 为不同缓存名称配置不同的策略
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
        
        // ==================== 永久存储（不设置过期时间）====================
        // 这些数据存储在Redis中作为数据库使用，而不是临时缓存
        // 系统配置和字典数据
        cacheConfigurations.put("dictionary", permanentStorageConfig());           // 字典数据（永久存储）
        cacheConfigurations.put("system-config", permanentStorageConfig());        // 系统配置（永久存储）
        cacheConfigurations.put("business-rule", permanentStorageConfig());        // 业务规则（永久存储）
        
        // 文件元数据（文件名映射、文件信息等）
        cacheConfigurations.put("file-metadata", permanentStorageConfig());        // 文件元数据（永久存储）
        cacheConfigurations.put("file-mapping", permanentStorageConfig());         // 文件名映射（永久存储）
        
        // 用户偏好和设置
        cacheConfigurations.put("user-preference", permanentStorageConfig());      // 用户偏好设置（永久存储）
        cacheConfigurations.put("user-settings", permanentStorageConfig());        // 用户设置（永久存储）
        
        // ==================== 静态资源缓存（30天）====================
        // 静态文件的元数据和访问路径（实际文件内容存储在文件系统或对象存储中）
        cacheConfigurations.put("static", staticResourceCacheConfig());
        cacheConfigurations.put("file", staticResourceCacheConfig());              // 文件访问路径和元数据
        cacheConfigurations.put("image", staticResourceCacheConfig());             // 图片元数据
        cacheConfigurations.put("audio", staticResourceCacheConfig());             // 音频元数据
        cacheConfigurations.put("video", staticResourceCacheConfig());             // 视频元数据
        
        // ==================== 热点数据缓存（7天）====================
        cacheConfigurations.put("hot", hotDataCacheConfig());
        cacheConfigurations.put("recommendation", hotDataCacheConfig());           // 推荐内容
        cacheConfigurations.put("popular", hotDataCacheConfig());                  // 热门内容
        
        // ==================== 会话数据缓存（2小时）====================
        cacheConfigurations.put("session", sessionCacheConfig());
        cacheConfigurations.put("online", sessionCacheConfig());                   // 在线状态
        cacheConfigurations.put("user-session", sessionCacheConfig());             // 用户会话

        return RedisCacheManager.builder(redisConnectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .transactionAware() // 支持事务
                .build();
    }
}