package com.ipaas.dto;

import lombok.*;

import java.util.UUID;

@Getter
@Builder
public class UsuarioResponseDTO {
    private UUID id;
    private String nome;
    private String email;
}
