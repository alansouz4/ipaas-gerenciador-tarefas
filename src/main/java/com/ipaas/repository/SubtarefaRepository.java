package com.ipaas.repository;

import com.ipaas.domain.Status;
import com.ipaas.domain.Subtarefa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SubtarefaRepository extends JpaRepository<Subtarefa, UUID> {
    List<Subtarefa> findByTarefaId(UUID tarefaId);
    boolean existsByTarefaIdAndStatusNot(UUID tarefaId, Status status);
}
