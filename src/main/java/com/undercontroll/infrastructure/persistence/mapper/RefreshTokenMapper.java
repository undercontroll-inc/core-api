package com.undercontroll.infrastructure.persistence.mapper;

import com.undercontroll.domain.model.RefreshToken;
import com.undercontroll.infrastructure.persistence.entity.RefreshTokenJpaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RefreshTokenMapper {

    RefreshToken toDomain(RefreshTokenJpaEntity entity);

    List<RefreshToken> toDomainList(List<RefreshTokenJpaEntity> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sessionVersion", expression = "java(domain.sessionVersion())")
    RefreshTokenJpaEntity toEntity(RefreshToken domain);

    @Mapping(target = "sessionVersion", expression = "java(domain.sessionVersion())")
    RefreshTokenJpaEntity toEntityWithId(RefreshToken domain);
}
