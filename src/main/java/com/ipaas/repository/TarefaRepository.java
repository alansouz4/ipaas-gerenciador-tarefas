package com.ipaas.repository;

import com.ipaas.domain.Status;
import com.ipaas.domain.Tarefa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TarefaRepository extends JpaRepository<Tarefa, UUID> {
    List<Tarefa> findByStatus(Status status);
    Page<Tarefa> findByStatusAndUsuarioId(Status status, UUID usuarioId, Pageable pageable);
    Page<Tarefa> findByUsuarioId(UUID usuarioId, Pageable pageable);
}
