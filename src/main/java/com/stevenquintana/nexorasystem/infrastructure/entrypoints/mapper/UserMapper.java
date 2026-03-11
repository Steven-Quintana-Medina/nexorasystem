package com.stevenquintana.nexorasystem.infrastructure.entrypoints.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import com.stevenquintana.nexorasystem.domain.model.User;
import com.stevenquintana.nexorasystem.infrastructure.entrypoints.dto.req.UserReqDto;
import com.stevenquintana.nexorasystem.infrastructure.entrypoints.dto.res.UserResDto;

@Mapper(componentModel = "spring", 
        unmappedTargetPolicy = ReportingPolicy.IGNORE, 
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface UserMapper {
    User toUser(UserReqDto userReqDto);
    UserResDto toUserResDto(User user);
}
