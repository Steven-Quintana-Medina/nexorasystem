package com.stevenquintana.nexorasystem.infrastructure.adapters.persistenceadapter.postgres.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Table("users")
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {
    @Id
    private Long id;
    
    @Column("identification_number")
    private String identificationNumber;
    
    @Column("name")
    private String name;
    
    @Column("mail")
    private String mail;
}
