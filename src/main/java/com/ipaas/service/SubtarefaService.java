package com.ipaas.service;

import com.ipaas.domain.Status;
import com.ipaas.domain.Subtarefa;
import com.ipaas.domain.Tarefa;
import com.ipaas.dto.StatusUpdateDTO;
import com.ipaas.dto.SubtarefaRequestDTO;
import com.ipaas.dto.SubtarefaResponseDTO;
import com.ipaas.exception.EntityNotFoundException;
import com.ipaas.repository.SubtarefaRepository;
import com.ipaas.repository.TarefaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubtarefaService {

    private final SubtarefaRepository subtarefaRepository;
    private final TarefaRepository tarefaRepository;

    @Transactional
    public SubtarefaResponseDTO criarSubtarefa(UUID tarefaId, SubtarefaRequestDTO requestDTO) {
        Tarefa tarefa = tarefaRepository.findById(tarefaId)
                .orElseThrow(() -> new EntityNotFoundException("Tarefa não encontrada."));

        Subtarefa subtarefa = Subtarefa.builder()
                .titulo(requestDTO.getTitulo())
                .descricao(requestDTO.getDescricao())
                .status(Status.PENDENTE)
                .tarefa(tarefa)
                .build();

        subtarefa = subtarefaRepository.saveAndFlush(subtarefa);
        return mapToResponseDTO(subtarefa);
    }

    @Transactional(readOnly = true)
    public List<SubtarefaResponseDTO> listarPorTarefa(UUID tarefaId) {
        if (!tarefaRepository.existsById(tarefaId)) {
            throw new EntityNotFoundException("Tarefa não encontrada.");
        }

        List<Subtarefa> subtarefas = subtarefaRepository.findByTarefaId(tarefaId);
        return subtarefas.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public SubtarefaResponseDTO atualizarStatus(UUID id, StatusUpdateDTO updateDTO) {
        Subtarefa subtarefa = subtarefaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Subtarefa não encontrada."));

        Status novoStatus = updateDTO.getStatus();

        if (novoStatus == Status.CONCLUIDA) {
            subtarefa.setDataConclusao(LocalDateTime.now());

        } else {
            subtarefa.setDataConclusao(null);
        }

        subtarefa.setStatus(novoStatus);
        subtarefa = subtarefaRepository.save(subtarefa);

        return mapToResponseDTO(subtarefa);
    }

    private SubtarefaResponseDTO mapToResponseDTO(Subtarefa subtarefa) {
        return SubtarefaResponseDTO.builder()
                .id(subtarefa.getId())
                .titulo(subtarefa.getTitulo())
                .descricao(subtarefa.getDescricao())
                .status(subtarefa.getStatus())
                .dataCriacao(subtarefa.getDataCriacao())
                .dataConclusao(subtarefa.getDataConclusao())
                .tarefaId(subtarefa.getTarefa().getId())
                .build();
    }
}
