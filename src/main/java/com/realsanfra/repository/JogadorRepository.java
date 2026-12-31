package com.realsanfra.repository;

import com.realsanfra.model.Jogador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JogadorRepository extends JpaRepository<Jogador, Long> {

    List<Jogador> findByUsuarioIsNull();

    Optional<Jogador> findByUsuario_Id(Long usuarioId);
}