package com.ipaas.controller;

import com.ipaas.dto.StatusUpdateDTO;
import com.ipaas.dto.SubtarefaRequestDTO;
import com.ipaas.dto.SubtarefaResponseDTO;
import com.ipaas.service.SubtarefaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class SubtarefaController {

    private final SubtarefaService subtarefaService;

    @PostMapping("/tarefas/{tarefaId}/subtarefas")
    public ResponseEntity<SubtarefaResponseDTO> criarSubtarefa(
            @PathVariable UUID tarefaId,
            @Valid @RequestBody SubtarefaRequestDTO requestDTO) {
        SubtarefaResponseDTO response = subtarefaService.criarSubtarefa(tarefaId, requestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/tarefas/{tarefaId}/subtarefas")
    public ResponseEntity<List<SubtarefaResponseDTO>> listarSubtarefas(
            @PathVariable UUID tarefaId) {
        List<SubtarefaResponseDTO> response = subtarefaService.listarPorTarefa(tarefaId);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/subtarefas/{id}/status")
    public ResponseEntity<SubtarefaResponseDTO> atualizarStatus(
            @PathVariable UUID id,
            @Valid @RequestBody StatusUpdateDTO updateDTO) {
        SubtarefaResponseDTO response = subtarefaService.atualizarStatus(id, updateDTO);
        return ResponseEntity.ok(response);
    }
}
