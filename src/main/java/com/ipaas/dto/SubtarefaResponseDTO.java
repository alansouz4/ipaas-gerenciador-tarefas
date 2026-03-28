package com.ipaas.dto;

import com.ipaas.domain.Status;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubtarefaResponseDTO {
    private UUID id;
    private String titulo;
    private String descricao;
    private Status status;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataConclusao;
    private UUID tarefaId;
}
