package com.ipaas.service;

import com.ipaas.domain.Usuario;
import com.ipaas.dto.UsuarioRequestDTO;
import com.ipaas.dto.UsuarioResponseDTO;
import com.ipaas.exception.BusinessRuleException;
import com.ipaas.exception.EntityNotFoundException;
import com.ipaas.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioResponseDTO criarUsuario(UsuarioRequestDTO requestDTO) {
        if (usuarioRepository.existsByEmail(requestDTO.getEmail())) {
            throw new BusinessRuleException("Já existe um usuário cadastrado com este e-mail.");
        }

        Usuario usuario = Usuario.builder()
                .nome(requestDTO.getNome())
                .email(requestDTO.getEmail())
                .build();

        usuario = usuarioRepository.save(usuario);

        return mapToResponseDTO(usuario);
    }

    public UsuarioResponseDTO buscarPorId(UUID id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado."));
        
        return mapToResponseDTO(usuario);
    }

    private UsuarioResponseDTO mapToResponseDTO(Usuario usuario) {
        return UsuarioResponseDTO.builder()
                .id(usuario.getId())
                .nome(usuario.getNome())
                .email(usuario.getEmail())
                .build();
    }
}
