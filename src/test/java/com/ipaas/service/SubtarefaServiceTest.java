package com.ipaas.service;

import com.ipaas.domain.Status;
import com.ipaas.domain.Subtarefa;
import com.ipaas.domain.Tarefa;
import com.ipaas.dto.StatusUpdateDTO;
import com.ipaas.dto.SubtarefaResponseDTO;
import com.ipaas.repository.SubtarefaRepository;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubtarefaServiceTest {

    @Mock
    private SubtarefaRepository subtarefaRepository;

    @InjectMocks
    private SubtarefaService subtarefaService;

    private Subtarefa subtarefa;
    private UUID id;

    @BeforeEach
    void setup() {
        id = UUID.randomUUID();
        Tarefa tarefa = new Tarefa();
        tarefa.setId(UUID.randomUUID());
        subtarefa = Subtarefa.builder()
                .id(id)
                .titulo("Sub Teste")
                .status(Status.PENDENTE)
                .tarefa(tarefa)
                .build();
    }

    @Test
    void atualizarStatus_DeveConcluirSubtarefaEAdicionarDataConclusao() {
        StatusUpdateDTO dto = new StatusUpdateDTO();
        dto.setStatus(Status.CONCLUIDA);

        when(subtarefaRepository.findById(id)).thenReturn(Optional.of(subtarefa));
        when(subtarefaRepository.save(any(Subtarefa.class))).thenReturn(subtarefa);

        SubtarefaResponseDTO response = subtarefaService.atualizarStatus(id, dto);

        assertEquals(Status.CONCLUIDA, response.getStatus());
        assertNotNull(subtarefa.getDataConclusao());
        verify(subtarefaRepository).save(subtarefa);
    }
}
