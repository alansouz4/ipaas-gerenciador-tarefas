package com.ipaas.service;

import com.ipaas.domain.Status;
import com.ipaas.domain.Tarefa;
import com.ipaas.domain.Usuario;
import com.ipaas.dto.StatusUpdateDTO;
import com.ipaas.dto.TarefaResponseDTO;
import com.ipaas.exception.BusinessRuleException;
import com.ipaas.exception.EntityNotFoundException;
import com.ipaas.repository.SubtarefaRepository;
import com.ipaas.repository.TarefaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TarefaServiceTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @Mock
    private SubtarefaRepository subtarefaRepository;

    @InjectMocks
    private TarefaService tarefaService;

    private Tarefa tarefaPendente;
    private UUID tarefaId;

    @BeforeEach
    void setup() {
        tarefaId = UUID.randomUUID();
        Usuario usuario = new Usuario(UUID.randomUUID(), "Teste", "teste@teste.com");
        tarefaPendente = Tarefa.builder()
                .id(tarefaId)
                .titulo("Tarefa Teste")
                .status(Status.PENDENTE)
                .usuario(usuario)
                .build();
    }

    @Test
    void atualizarStatus_DeveConcluirTarefa_QuandoNaoTemSubtarefasPendentes() {
        StatusUpdateDTO updateDTO = new StatusUpdateDTO();
        updateDTO.setStatus(Status.CONCLUIDA);

        when(tarefaRepository.findById(tarefaId)).thenReturn(Optional.of(tarefaPendente));
        when(subtarefaRepository.existsByTarefaIdAndStatusNot(tarefaId, Status.CONCLUIDA)).thenReturn(false);
        when(tarefaRepository.saveAndFlush(any(Tarefa.class))).thenReturn(tarefaPendente);

        TarefaResponseDTO result = tarefaService.atualizarStatus(tarefaId, updateDTO);

        assertEquals(Status.CONCLUIDA, result.getStatus());
        assertNotNull(tarefaPendente.getDataConclusao());
        verify(tarefaRepository).saveAndFlush(tarefaPendente);
    }

    @Test
    void atualizarStatus_DeveLancarExcecao_QuandoTemSubtarefasPendentesEStatusConcluida() {
        StatusUpdateDTO updateDTO = new StatusUpdateDTO();
        updateDTO.setStatus(Status.CONCLUIDA);

        when(tarefaRepository.findById(tarefaId)).thenReturn(Optional.of(tarefaPendente));
        when(subtarefaRepository.existsByTarefaIdAndStatusNot(tarefaId, Status.CONCLUIDA)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> tarefaService.atualizarStatus(tarefaId, updateDTO));
        
        verify(tarefaRepository, never()).save(any());
    }

    @Test
    void atualizarStatus_DeveLancarExcecao_QuandoTarefaNaoEncontrada() {
        when(tarefaRepository.findById(tarefaId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> tarefaService.atualizarStatus(tarefaId, new StatusUpdateDTO()));
    }
}
