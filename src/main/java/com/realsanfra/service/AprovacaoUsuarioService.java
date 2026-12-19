
package com.realsanfra.service;

import com.realsanfra.model.*;
import com.realsanfra.repository.*;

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
            Long responsavelId,
            StatusCadastro decisao) {

        if (decisao != StatusCadastro.APROVADO
                && decisao != StatusCadastro.REJEITADO) {
            throw new IllegalArgumentException(
                    "Decisão inválida."
            );
        }

        Usuario responsavel = usuarioRepository.findById(responsavelId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Responsável não encontrado."
                ));

        boolean autorizado =
                responsavel.getPerfil() == PerfilUsuario.ADMINISTRADOR
                        || responsavel.getPerfil() == PerfilUsuario.DIRETORIA;

        if (!autorizado
                || responsavel.getStatus() != StatusCadastro.APROVADO) {
            throw new SecurityException(
                    "Você não possui autorização para aprovar cadastros."
            );
        }

        Usuario solicitante = usuarioRepository.findById(solicitanteId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Solicitação não encontrada."
                ));

        if (solicitante.getStatus() != StatusCadastro.PENDENTE) {
            throw new IllegalStateException(
                    "Esta solicitação já foi analisada."
            );
        }

        if (solicitante.getId().equals(responsavel.getId())) {
            throw new SecurityException(
                    "Você não pode aprovar seu próprio cadastro."
            );
        }

        solicitante.setStatus(decisao);
        usuarioRepository.save(solicitante);

        RegistroAprovacao registro = new RegistroAprovacao();
        registro.setUsuarioSolicitante(solicitante);
        registro.setResponsavel(responsavel);
        registro.setDecisao(decisao);

        registroRepository.save(registro);
    }
}
