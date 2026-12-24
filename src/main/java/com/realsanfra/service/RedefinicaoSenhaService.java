
package com.realsanfra.service;

import com.realsanfra.config.UsuarioPrincipal;
import com.realsanfra.model.Usuario;
import com.realsanfra.model.PerfilUsuario;
import com.realsanfra.model.StatusCadastro;
import com.realsanfra.repository.UsuarioRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

@Service
public class RedefinicaoSenhaService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    private static final SecureRandom RANDOM = new SecureRandom();

    private static final String CARACTERES =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%";

    public RedefinicaoSenhaService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public String gerarSenhaTemporaria(
            Long usuarioId,
            Authentication authentication) {

        // 1. Validar autenticação
        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof UsuarioPrincipal principal)) {

            throw new SecurityException("Acesso não autorizado.");
        }

        // 2. Buscar novamente o responsável no banco
        Long responsavelId = principal.getUsuario().getId();

        Usuario responsavel = usuarioRepository.findById(responsavelId)
                .orElseThrow(() ->
                        new SecurityException("Responsável não encontrado.")
                );

        // 3. Validar perfil e situação atual do responsável
        boolean autorizado =
                responsavel.getStatus() == StatusCadastro.APROVADO
                        && (responsavel.getPerfil() == PerfilUsuario.ADMINISTRADOR
                        || responsavel.getPerfil() == PerfilUsuario.DIRETORIA);

        if (!autorizado) {
            throw new SecurityException(
                    "Você não tem permissão para redefinir senhas."
            );
        }

        // 4. Buscar a conta que terá a senha redefinida
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Usuário não encontrado.")
                );

        // 5. Permitir somente contas aprovadas
        if (usuario.getStatus() != StatusCadastro.APROVADO) {
            throw new IllegalStateException(
                    "Só é possível redefinir senhas de contas aprovadas."
            );
        }

        // 6. Impedir redefinição da própria senha
        if (usuario.getId().equals(responsavel.getId())) {
            throw new SecurityException(
                    "Você não pode redefinir sua própria senha por este recurso."
            );
        }

        // 7. Gerar senha temporária
        String senhaTemporaria = gerarSenhaAleatoria();

        // 8. Armazenar somente o hash da senha
        usuario.setSenha(passwordEncoder.encode(senhaTemporaria));

        // 9. Obrigar o usuário a trocar a senha no próximo acesso
        usuario.setTrocarSenhaObrigatorio(true);

        usuarioRepository.save(usuario);

        // 10. Retornar a senha para exibição única à diretoria
        return senhaTemporaria;
    }

    private String gerarSenhaAleatoria() {

        StringBuilder senha = new StringBuilder();

        for (int i = 0; i < 16; i++) {
            int indice = RANDOM.nextInt(CARACTERES.length());
            senha.append(CARACTERES.charAt(indice));
        }

        return senha.toString();
    }
}
