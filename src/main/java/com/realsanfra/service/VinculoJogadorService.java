
package com.realsanfra.service;

import com.realsanfra.model.Jogador;
import com.realsanfra.model.Usuario;
import com.realsanfra.model.PerfilUsuario;
import com.realsanfra.model.StatusCadastro;

import com.realsanfra.repository.JogadorRepository;
import com.realsanfra.repository.UsuarioRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VinculoJogadorService {

    private final UsuarioRepository usuarioRepository;
    private final JogadorRepository jogadorRepository;

    public VinculoJogadorService(
            UsuarioRepository usuarioRepository,
            JogadorRepository jogadorRepository) {

        this.usuarioRepository = usuarioRepository;
        this.jogadorRepository = jogadorRepository;
    }

    @Transactional
    public void vincular(
            Long usuarioId,
            Long jogadorId,
            Authentication authentication) {

        // VERIFICAR AUTORIZAÇÃO
        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new SecurityException(
                    "Usuário não autenticado.");
        }

        boolean autorizado = authentication.getAuthorities()
                .stream()
                .anyMatch(autoridade ->
                        autoridade.getAuthority().equals("ROLE_ADMINISTRADOR")
                                || autoridade.getAuthority().equals("ROLE_DIRETORIA"));

        if (!autorizado) {
            throw new SecurityException(
                    "Somente a diretoria pode realizar associações.");
        }

        // BUSCAR A CONTA
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Conta de usuário não encontrada."));

        // BUSCAR O JOGADOR
        Jogador jogador = jogadorRepository.findById(jogadorId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Jogador não encontrado."));

        // VERIFICAR SE A CONTA ESTÁ APROVADA
        if (usuario.getStatus() != StatusCadastro.APROVADO) {
            throw new IllegalStateException(
                    "A conta precisa estar aprovada.");
        }

        // VERIFICAR O PERFIL DA CONTA
        if (usuario.getPerfil() != PerfilUsuario.JOGADOR) {
            throw new IllegalStateException(
                    "Somente contas com perfil JOGADOR podem ser vinculadas.");
        }

        // VERIFICAR SE A CONTA JÁ POSSUI UM JOGADOR
        if (usuario.getJogador() != null) {
            throw new IllegalStateException(
                    "Esta conta já está vinculada a um jogador.");
        }

        // VERIFICAR SE O JOGADOR JÁ POSSUI UMA CONTA
        if (jogador.getUsuario() != null) {
            throw new IllegalStateException(
                    "Este jogador já possui uma conta vinculada.");
        }

        // REALIZAR O VÍNCULO
        jogador.setUsuario(usuario);
        usuario.setJogador(jogador);

        // SALVAR O LADO RESPONSÁVEL PELA CHAVE ESTRANGEIRA
        jogadorRepository.save(jogador);
    }
}

