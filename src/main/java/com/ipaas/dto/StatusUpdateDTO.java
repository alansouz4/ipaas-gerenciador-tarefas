package com.ipaas.dto;

import com.ipaas.domain.Status;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StatusUpdateDTO {

    @NotNull(message = "O status é obrigatório")
    private Status status;
}
