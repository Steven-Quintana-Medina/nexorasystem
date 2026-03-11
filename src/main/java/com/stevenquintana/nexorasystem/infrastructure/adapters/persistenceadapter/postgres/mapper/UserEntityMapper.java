package com.stevenquintana.nexorasystem.infrastructure.adapters.persistenceadapter.postgres.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import com.stevenquintana.nexorasystem.domain.model.User;
import com.stevenquintana.nexorasystem.infrastructure.adapters.persistenceadapter.postgres.entity.UserEntity;

@Mapper(componentModel = "spring", 
        unmappedTargetPolicy = ReportingPolicy.IGNORE, 
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface UserEntityMapper {
    User toModel(UserEntity userEntity);

    UserEntity toEntity(User user);
}
