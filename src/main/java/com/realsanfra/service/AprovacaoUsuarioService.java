
package com.realsanfra.service;

import com.realsanfra.config.UsuarioPrincipal;
import com.realsanfra.model.*;
import com.realsanfra.repository.*;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AprovacaoUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RegistroAprovacaoRepository registroRepository;

    public AprovacaoUsuarioService(
            UsuarioRepository usuarioRepository,
            RegistroAprovacaoRepository registroRepository) {

        this.usuarioRepository = usuarioRepository;
        this.registroRepository = registroRepository;
    }

    @Transactional
    public void decidirCadastro(
            Long solicitanteId,
            StatusCadastro decisao,
            Authentication authentication) {

        // Verifica se existe um usuário autenticado
        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal()
                instanceof UsuarioPrincipal principal)) {

            throw new SecurityException(
                    "Usuário não autenticado."
            );
        }

        // Obtém o responsável diretamente da sessão
        Usuario responsavel = principal.getUsuario();

        // Verifica se a decisão é válida
        if (decisao != StatusCadastro.APROVADO
                && decisao != StatusCadastro.REJEITADO) {

            throw new IllegalArgumentException(
                    "Decisão inválida."
            );
        }

        // Verifica se o responsável possui autorização
        boolean autorizado =
                responsavel.getPerfil() == PerfilUsuario.ADMINISTRADOR
                        || responsavel.getPerfil() == PerfilUsuario.DIRETORIA;

        if (!autorizado
                || responsavel.getStatus() != StatusCadastro.APROVADO) {

            throw new SecurityException(
                    "Você não possui autorização para aprovar cadastros."
            );
        }

        // Busca o cadastro que será analisado
        Usuario solicitante = usuarioRepository.findById(solicitanteId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Solicitação não encontrada."
                ));

        // Impede que uma solicitação já analisada seja alterada
        if (solicitante.getStatus() != StatusCadastro.PENDENTE) {

            throw new IllegalStateException(
                    "Esta solicitação já foi analisada."
            );
        }

        // Impede aprovação ou rejeição do próprio cadastro
        if (solicitante.getId().equals(responsavel.getId())) {

            throw new SecurityException(
                    "Você não pode aprovar seu próprio cadastro."
            );
        }

        // Atualiza o status do cadastro
        solicitante.setStatus(decisao);
        usuarioRepository.save(solicitante);

        // Registra quem realizou a decisão
        RegistroAprovacao registro = new RegistroAprovacao();

        registro.setUsuarioSolicitante(solicitante);
        registro.setResponsavel(responsavel);
        registro.setDecisao(decisao);

        registroRepository.save(registro);
    }
}
