

package com.realsanfra.repository;

import com.realsanfra.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findByNomeUsuario(String nomeUsuario);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByNomeUsuarioIgnoreCase(String nomeUsuario);
}

