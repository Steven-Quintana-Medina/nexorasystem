package com.stevenquintana.nexorasystem.infrastructure.entrypoints.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class UserResDto {
    private Long id;
    private String identificationNumber;
    private String name;
    private String mail;
}
