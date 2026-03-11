package com.stevenquintana.nexorasystem.infrastructure.entrypoints.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class UserReqDto {
    private String identificationNumber;
    private String name;
    private String mail;
}
