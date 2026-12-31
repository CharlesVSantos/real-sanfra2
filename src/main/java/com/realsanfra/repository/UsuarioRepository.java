package com.realsanfra.repository;

import com.realsanfra.model.PerfilUsuario;
import com.realsanfra.model.Usuario;
import com.realsanfra.model.StatusCadastro;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findByNomeUsuario(String nomeUsuario);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByNomeUsuarioIgnoreCase(String nomeUsuario);

    List<Usuario> findByStatus(StatusCadastro status);

    List<Usuario> findByStatusAndPerfilAndJogadorIsNull(
            StatusCadastro status,
            PerfilUsuario perfil
    );

    List<Usuario> findByStatusAndPerfilInAndJogadorIsNull(
            StatusCadastro status,
            List<PerfilUsuario> perfis
    );
}
