package com.realsanfra.service;

import com.realsanfra.config.UsuarioPrincipal;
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

        // 1. Verificar autenticação e identidade do responsável
        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof UsuarioPrincipal principal)) {

            throw new SecurityException(
                    "Usuário não autenticado ou sessão inválida."
            );
        }

        // 2. Buscar novamente o responsável no banco
        Usuario responsavel = usuarioRepository.findById(
                principal.getUsuario().getId()
        ).orElseThrow(() ->
                new SecurityException("Responsável não encontrado.")
        );

        // 3. Confirmar autorização atual do responsável
        boolean autorizado =
                responsavel.getStatus() == StatusCadastro.APROVADO
                        && (responsavel.getPerfil() == PerfilUsuario.ADMINISTRADOR
                        || responsavel.getPerfil() == PerfilUsuario.DIRETORIA);

        if (!autorizado) {
            throw new SecurityException(
                    "Somente administradores e membros aprovados da diretoria podem realizar associações."
            );
        }

        // 4. Buscar a conta que será vinculada
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Conta de usuário não encontrada."
                        )
                );

        // 5. Buscar o jogador
        Jogador jogador = jogadorRepository.findById(jogadorId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Jogador não encontrado."
                        )
                );

        // 6. Verificar se a conta está aprovada
        if (usuario.getStatus() != StatusCadastro.APROVADO) {
            throw new IllegalStateException(
                    "A conta precisa estar aprovada."
            );
        }

        // 7. Verificar o perfil da conta
        if (usuario.getPerfil() != PerfilUsuario.JOGADOR) {
            throw new IllegalStateException(
                    "Somente contas com perfil JOGADOR podem ser vinculadas."
            );
        }

        // 8. Verificar se a conta já possui um jogador
        if (usuario.getJogador() != null) {
            throw new IllegalStateException(
                    "Esta conta já está vinculada a um jogador."
            );
        }

        // 9. Verificar se o jogador já possui uma conta
        if (jogador.getUsuario() != null) {
            throw new IllegalStateException(
                    "Este jogador já possui uma conta vinculada."
            );
        }

        // 10. Realizar o vínculo
        jogador.setUsuario(usuario);
        usuario.setJogador(jogador);

        // 11. Salvar o lado responsável pela chave estrangeira
        jogadorRepository.save(jogador);
    }
}
