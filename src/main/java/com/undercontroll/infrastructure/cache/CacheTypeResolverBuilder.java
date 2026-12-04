package com.undercontroll.infrastructure.cache;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.cfg.MapperConfig;
import com.fasterxml.jackson.databind.jsontype.NamedType;
import com.fasterxml.jackson.databind.jsontype.PolymorphicTypeValidator;
import com.fasterxml.jackson.databind.jsontype.TypeIdResolver;
import java.util.Collection;

public final class CacheTypeResolverBuilder extends ObjectMapper.DefaultTypeResolverBuilder {

    public CacheTypeResolverBuilder(PolymorphicTypeValidator validator) {
        super(ObjectMapper.DefaultTyping.EVERYTHING, validator);
        init(JsonTypeInfo.Id.CLASS, null);
        inclusion(JsonTypeInfo.As.PROPERTY);
    }

    @Override
    protected TypeIdResolver idResolver(MapperConfig<?> config, JavaType baseType,
                                        PolymorphicTypeValidator validator, Collection<NamedType> subtypes,
                                        boolean forSerialization, boolean forDeserialization) {
        return new CacheTypeIdResolver(baseType, config, validator);
    }
}
