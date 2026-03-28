package com.ipaas.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ipaas.domain.Status;
import com.ipaas.domain.Subtarefa;
import com.ipaas.domain.Tarefa;
import com.ipaas.domain.Usuario;
import com.ipaas.dto.StatusUpdateDTO;
import com.ipaas.dto.SubtarefaRequestDTO;
import com.ipaas.repository.SubtarefaRepository;
import com.ipaas.repository.TarefaRepository;
import com.ipaas.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SubtarefaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TarefaRepository tarefaRepository;

    @Autowired
    private SubtarefaRepository subtarefaRepository;

    private Tarefa tarefaPersistida;

    @BeforeEach
    void setUp() {
        subtarefaRepository.deleteAll();
        tarefaRepository.deleteAll();
        usuarioRepository.deleteAll();

        Usuario usuario = usuarioRepository.save(
                Usuario.builder()
                        .nome("Usuário Subtarefa Teste")
                        .email("subtarefa.teste@email.com")
                        .build()
        );

        tarefaPersistida = tarefaRepository.save(
                Tarefa.builder()
                        .titulo("Tarefa pai para subtarefas")
                        .status(Status.PENDENTE)
                        .usuario(usuario)
                        .build()
        );
    }

    // POST /tarefas/{tarefaId}/subtarefas

    @Nested
    class CriarSubtarefa {

        @Test
        void deveCriarSubtarefaComSucesso() throws Exception {
            SubtarefaRequestDTO request = new SubtarefaRequestDTO();
            request.setTitulo("Subtarefa de integração");
            request.setDescricao("Descrição da subtarefa");

            mockMvc.perform(post("/tarefas/{tarefaId}/subtarefas", tarefaPersistida.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNotEmpty())
                    .andExpect(jsonPath("$.titulo").value("Subtarefa de integração"))
                    .andExpect(jsonPath("$.descricao").value("Descrição da subtarefa"))
                    .andExpect(jsonPath("$.status").value("PENDENTE"))
                    .andExpect(jsonPath("$.tarefaId").value(tarefaPersistida.getId().toString()))
                    .andExpect(jsonPath("$.dataCriacao").isNotEmpty())
                    .andExpect(jsonPath("$.dataConclusao").doesNotExist());
        }


        @Test
        void deveRetornar400QuandoTituloAusente() throws Exception {
            SubtarefaRequestDTO request = new SubtarefaRequestDTO();
            request.setDescricao("Sem título");

            mockMvc.perform(post("/tarefas/{tarefaId}/subtarefas", tarefaPersistida.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.errors.titulo").exists());
        }
    }

    // PATCH /subtarefas/{id}/status

    @Nested
    class AtualizarStatusSubtarefa {

        private Subtarefa subtarefaPersistida;

        @BeforeEach
        void setUpSubtarefa() {
            subtarefaPersistida = subtarefaRepository.save(
                    Subtarefa.builder()
                            .titulo("Subtarefa para atualizar")
                            .status(Status.PENDENTE)
                            .tarefa(tarefaPersistida)
                            .build()
            );
        }

        @Test
        void deveConcluirSubtarefaESetarDataConclusao() throws Exception {
            StatusUpdateDTO updateDTO = new StatusUpdateDTO();
            updateDTO.setStatus(Status.CONCLUIDA);

            mockMvc.perform(patch("/subtarefas/{id}/status", subtarefaPersistida.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateDTO)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(subtarefaPersistida.getId().toString()))
                    .andExpect(jsonPath("$.status").value("CONCLUIDA"))
                    .andExpect(jsonPath("$.dataConclusao").isNotEmpty());
        }

        @Test
        void deveRetornar200AoEnviarEmAndamento() throws Exception {
            StatusUpdateDTO updateDTO = new StatusUpdateDTO();
            updateDTO.setStatus(Status.EM_ANDAMENTO);

            mockMvc.perform(patch("/subtarefas/{id}/status", subtarefaPersistida.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateDTO)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(subtarefaPersistida.getId().toString()))
                    .andExpect(jsonPath("$.status").value("EM_ANDAMENTO"))
                    .andExpect(jsonPath("$.dataConclusao").doesNotExist());
        }

        @Test
        void deveRetornar404QuandoSubtarefaNaoExiste() throws Exception {
            StatusUpdateDTO updateDTO = new StatusUpdateDTO();
            updateDTO.setStatus(Status.CONCLUIDA);

            mockMvc.perform(patch("/subtarefas/{id}/status", UUID.randomUUID())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateDTO)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.message").value("Subtarefa não encontrada."));
        }

    }
}
