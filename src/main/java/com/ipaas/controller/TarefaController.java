package com.ipaas.controller;

import com.ipaas.domain.Status;
import com.ipaas.dto.StatusUpdateDTO;
import com.ipaas.dto.TarefaRequestDTO;
import com.ipaas.dto.TarefaResponseDTO;
import com.ipaas.service.TarefaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/tarefas")
@RequiredArgsConstructor
public class TarefaController {

    private final TarefaService tarefaService;

    @PostMapping
    public ResponseEntity<TarefaResponseDTO> criarTarefa(@Valid @RequestBody TarefaRequestDTO requestDTO) {
        TarefaResponseDTO response = tarefaService.criarTarefa(requestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<TarefaResponseDTO>> listarTarefas(
            @RequestParam(required = false) Status status) {
        List<TarefaResponseDTO> response = tarefaService.listarTarefas(status);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<Page<TarefaResponseDTO>> listarTarefasPorUsuario(
            @PathVariable UUID usuarioId,
            @RequestParam(required = false) Status status,
            @ParameterObject @PageableDefault(size = 10, page = 0) Pageable pageable) {
        Page<TarefaResponseDTO> response = tarefaService.listarTarefasPorUsuario(status, usuarioId, pageable);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TarefaResponseDTO> atualizarStatus(
            @PathVariable UUID id,
            @Valid @RequestBody StatusUpdateDTO updateDTO) {
        TarefaResponseDTO response = tarefaService.atualizarStatus(id, updateDTO);
        return ResponseEntity.ok(response);
    }
}
