package com.ipaas.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SubtarefaRequestDTO {

    @NotBlank(message = "O título é obrigatório")
    private String titulo;

    private String descricao;
}
