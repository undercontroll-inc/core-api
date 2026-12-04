package com.undercontroll.infrastructure.cache;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;

public final class CompatibleCacheSerializer extends GenericJackson2JsonRedisSerializer {

    public CompatibleCacheSerializer(ObjectMapper mapper) {
        super(mapper);
    }

    @Override
    protected JavaType resolveType(byte[] source, Class<?> type) {
        // Let Jackson resolve the root identifier through the same aliases as nested values.
        return getObjectMapper().constructType(type);
    }
}
