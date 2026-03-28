package com.ipaas.service;

import com.ipaas.domain.Status;
import com.ipaas.domain.Tarefa;
import com.ipaas.domain.Usuario;
import com.ipaas.dto.StatusUpdateDTO;
import com.ipaas.dto.TarefaRequestDTO;
import com.ipaas.dto.TarefaResponseDTO;
import com.ipaas.exception.BusinessRuleException;
import com.ipaas.exception.EntityNotFoundException;
import com.ipaas.repository.SubtarefaRepository;
import com.ipaas.repository.TarefaRepository;
import com.ipaas.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TarefaService {

    private final TarefaRepository tarefaRepository;
    private final UsuarioRepository usuarioRepository;
    private final SubtarefaRepository subtarefaRepository;

    @Transactional
    public TarefaResponseDTO criarTarefa(TarefaRequestDTO requestDTO) {
        Usuario usuario = usuarioRepository.findById(requestDTO.getUsuarioId())
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado."));

        Tarefa tarefa = Tarefa.builder()
                .titulo(requestDTO.getTitulo())
                .descricao(requestDTO.getDescricao())
                .status(Status.PENDENTE)
                .usuario(usuario)
                .build();

        tarefa = tarefaRepository.saveAndFlush(tarefa);
        return mapToResponseDTO(tarefa);
    }

    @Transactional(readOnly = true)
    public List<TarefaResponseDTO> listarTarefas(Status status) {
        List<Tarefa> tarefas;
        if (status != null) {
            tarefas = tarefaRepository.findByStatus(status);
        } else {
            tarefas = tarefaRepository.findAll();
        }
        return tarefas.stream().map(this::mapToResponseDTO).toList();
    }

    @Transactional(readOnly = true)
    public Page<TarefaResponseDTO> listarTarefasPorUsuario(Status status, UUID usuarioId, Pageable pageable) {
        Page<Tarefa> tarefas;
        if (status != null) {
            tarefas = tarefaRepository.findByStatusAndUsuarioId(status, usuarioId, pageable);
        } else {
            tarefas = tarefaRepository.findByUsuarioId(usuarioId, pageable);
        }
        return tarefas.map(this::mapToResponseDTO);
    }

    @Transactional
    public TarefaResponseDTO atualizarStatus(UUID id, StatusUpdateDTO updateDTO) {
        Tarefa tarefa = tarefaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tarefa não encontrada."));

        Status novoStatus = updateDTO.getStatus();

        if (novoStatus == Status.CONCLUIDA) {
            boolean temSubtarefaPendente = subtarefaRepository.existsByTarefaIdAndStatusNot(id, Status.CONCLUIDA);
            if (temSubtarefaPendente) {
                throw new BusinessRuleException("Não é possível concluir a tarefa pois existem subtarefas não concluídas.");
            }
            tarefa.setDataConclusao(LocalDateTime.now());

        } else {
            tarefa.setDataConclusao(null);
        }

        tarefa.setStatus(novoStatus);
        tarefa = tarefaRepository.save(tarefa);

        return mapToResponseDTO(tarefa);
    }

    public TarefaResponseDTO mapToResponseDTO(Tarefa tarefa) {
        return TarefaResponseDTO.builder()
                .id(tarefa.getId())
                .titulo(tarefa.getTitulo())
                .descricao(tarefa.getDescricao())
                .status(tarefa.getStatus())
                .dataCriacao(tarefa.getDataCriacao())
                .dataConclusao(tarefa.getDataConclusao())
                .usuarioId(tarefa.getUsuario().getId())
                .build();
    }
}
