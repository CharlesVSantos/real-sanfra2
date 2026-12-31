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

        // 1. Verificar autenticação
        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal()
                instanceof UsuarioPrincipal principal)) {

            throw new SecurityException(
                    "Usuário não autenticado ou sessão inválida."
            );
        }

        // 2. Verificar identidade do responsável
        if (principal.getUsuario() == null
                || principal.getUsuario().getId() == null) {

            throw new SecurityException(
                    "Não foi possível identificar o responsável."
            );
        }

        // 3. Buscar responsável atualizado no banco
        Usuario responsavel = usuarioRepository.findById(
                principal.getUsuario().getId()
        ).orElseThrow(() ->
                new SecurityException("Responsável não encontrado.")
        );

        // 4. Confirmar autorização atual
        boolean autorizado =
                responsavel.getStatus() == StatusCadastro.APROVADO
                        && (responsavel.getPerfil() == PerfilUsuario.ADMINISTRADOR
                        || responsavel.getPerfil() == PerfilUsuario.DIRETORIA);

        if (!autorizado) {
            throw new SecurityException(
                    "Somente administradores e membros aprovados "
                            + "da diretoria podem realizar associações."
            );
        }

        // 5. Validar identificadores
        if (usuarioId == null || jogadorId == null) {
            throw new IllegalArgumentException(
                    "Selecione uma conta e um jogador."
            );
        }

        // 6. Buscar conta
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Conta de usuário não encontrada."
                        )
                );

        // 7. Buscar jogador
        Jogador jogador = jogadorRepository.findById(jogadorId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Jogador não encontrado."
                        )
                );

        // 8. Verificar aprovação
        if (usuario.getStatus() != StatusCadastro.APROVADO) {
            throw new IllegalStateException(
                    "A conta precisa estar aprovada."
            );
        }

        // 9. Permitir somente os perfis previstos
        if (usuario.getPerfil() != PerfilUsuario.JOGADOR
                && usuario.getPerfil() != PerfilUsuario.DIRETORIA
                && usuario.getPerfil() != PerfilUsuario.ADMINISTRADOR) {

            throw new IllegalStateException(
                    "O perfil desta conta não permite associação."
            );
        }

        // 10. Verificar vínculo existente na conta
        if (usuario.getJogador() != null) {
            throw new IllegalStateException(
                    "Esta conta já está vinculada a um jogador."
            );
        }

        // 11. Verificar vínculo existente no jogador
        if (jogador.getUsuario() != null) {
            throw new IllegalStateException(
                    "Este jogador já possui uma conta vinculada."
            );
        }

        // 12. Realizar associação
        jogador.setUsuario(usuario);
        usuario.setJogador(jogador);

        // 13. Salvar o lado proprietário da chave estrangeira
        jogadorRepository.save(jogador);
    }
}
