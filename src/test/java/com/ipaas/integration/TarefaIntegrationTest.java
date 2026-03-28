package com.ipaas.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ipaas.domain.Status;
import com.ipaas.domain.Usuario;
import com.ipaas.dto.StatusUpdateDTO;
import com.ipaas.dto.TarefaRequestDTO;
import com.ipaas.repository.SubtarefaRepository;
import com.ipaas.repository.TarefaRepository;
import com.ipaas.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TarefaIntegrationTest {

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

    private Usuario usuarioPersistido;

    @BeforeEach
    void setUp() {
        subtarefaRepository.deleteAll();
        tarefaRepository.deleteAll();
        usuarioRepository.deleteAll();

        usuarioPersistido = usuarioRepository.save(
                Usuario.builder()
                        .nome("Alan Teste")
                        .email("alan.teste@email.com")
                        .build()
        );
    }

    @Nested
    class CriarTarefa {

        @Test
        void deveCriarTarefaComSucesso() throws Exception {
            TarefaRequestDTO request = new TarefaRequestDTO();
            request.setTitulo("Tarefa de integração");
            request.setDescricao("Descrição da tarefa");
            request.setUsuarioId(usuarioPersistido.getId());

            mockMvc.perform(post("/tarefas")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNotEmpty())
                    .andExpect(jsonPath("$.titulo").value("Tarefa de integração"))
                    .andExpect(jsonPath("$.descricao").value("Descrição da tarefa"))
                    .andExpect(jsonPath("$.status").value("PENDENTE"))
                    .andExpect(jsonPath("$.usuarioId").value(usuarioPersistido.getId().toString()))
                    .andExpect(jsonPath("$.dataCriacao").isNotEmpty())
                    .andExpect(jsonPath("$.dataConclusao").doesNotExist());
        }

        @Test
        void deveRetornar400QuandoTituloAusente() throws Exception {
            TarefaRequestDTO request = new TarefaRequestDTO();
            request.setDescricao("Sem título");
            request.setUsuarioId(usuarioPersistido.getId());

            mockMvc.perform(post("/tarefas")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.errors.titulo").exists());
        }


        @Test
        void deveRetornar404QuandoUsuarioNaoExiste() throws Exception {
            TarefaRequestDTO request = new TarefaRequestDTO();
            request.setTitulo("Tarefa com usuário inválido");
            request.setUsuarioId(UUID.randomUUID());

            mockMvc.perform(post("/tarefas")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.message").value("Usuário não encontrado."));
        }
    }

    @Nested
    class AtualizarStatusTarefa {

        @Test
        void deveRetornar200AoEnviarEmAndamento() throws Exception {
            TarefaRequestDTO criarRequest = new TarefaRequestDTO();
            criarRequest.setTitulo("Tarefa para atualizar");
            criarRequest.setUsuarioId(usuarioPersistido.getId());

            MvcResult resultado = mockMvc.perform(post("/tarefas")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(criarRequest)))
                    .andExpect(status().isCreated())
                    .andReturn();

            String tarefaIdStr = objectMapper.readTree(resultado.getResponse().getContentAsString())
                    .get("id").asText();

            StatusUpdateDTO updateDTO = new StatusUpdateDTO();
            updateDTO.setStatus(Status.EM_ANDAMENTO);

            mockMvc.perform(patch("/tarefas/{id}/status", tarefaIdStr)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateDTO)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(tarefaIdStr))
                    .andExpect(jsonPath("$.status").value("EM_ANDAMENTO"));
        }

        @Test
        void deveConcluirTarefaSemSubtarefasPendentes() throws Exception {
            // Cria tarefa
            TarefaRequestDTO criarRequest = new TarefaRequestDTO();
            criarRequest.setTitulo("Tarefa para concluir");
            criarRequest.setUsuarioId(usuarioPersistido.getId());

            MvcResult resultado = mockMvc.perform(post("/tarefas")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(criarRequest)))
                    .andExpect(status().isCreated())
                    .andReturn();

            String tarefaIdStr = objectMapper.readTree(resultado.getResponse().getContentAsString())
                    .get("id").asText();

            // Conclui tarefa
            StatusUpdateDTO updateDTO = new StatusUpdateDTO();
            updateDTO.setStatus(Status.CONCLUIDA);

            mockMvc.perform(patch("/tarefas/{id}/status", tarefaIdStr)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateDTO)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("CONCLUIDA"))
                    .andExpect(jsonPath("$.dataConclusao").isNotEmpty());
        }

        @Test
        void deveRetornar422AoConcluirTarefaComSubtarefasPendentes() throws Exception {
            // Cria a tarefa
            TarefaRequestDTO criarRequest = new TarefaRequestDTO();
            criarRequest.setTitulo("Tarefa com subtarefa pendente");
            criarRequest.setUsuarioId(usuarioPersistido.getId());

            MvcResult resultado = mockMvc.perform(post("/tarefas")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(criarRequest)))
                    .andExpect(status().isCreated())
                    .andReturn();

            String tarefaIdStr = objectMapper.readTree(resultado.getResponse().getContentAsString())
                    .get("id").asText();

            // Adiciona uma subtarefa (ficará PENDENTE)
            var subtarefaRequest = new com.ipaas.dto.SubtarefaRequestDTO();
            subtarefaRequest.setTitulo("Subtarefa pendente");

            mockMvc.perform(post("/tarefas/{tarefaId}/subtarefas", tarefaIdStr)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(subtarefaRequest)))
                    .andExpect(status().isCreated());

            // Tenta concluir a tarefa
            StatusUpdateDTO updateDTO = new StatusUpdateDTO();
            updateDTO.setStatus(Status.CONCLUIDA);

            mockMvc.perform(patch("/tarefas/{id}/status", tarefaIdStr)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateDTO)))
                    .andExpect(status().isUnprocessableEntity())
                    .andExpect(jsonPath("$.status").value(422))
                    .andExpect(jsonPath("$.message").value(
                            "Não é possível concluir a tarefa pois existem subtarefas não concluídas."));
        }

        @Test
        void deveRetornar404QuandoTarefaNaoExiste() throws Exception {
            StatusUpdateDTO updateDTO = new StatusUpdateDTO();
            updateDTO.setStatus(Status.EM_ANDAMENTO);

            mockMvc.perform(patch("/tarefas/{id}/status", UUID.randomUUID())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateDTO)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.message").value("Tarefa não encontrada."));
        }
    }
}
