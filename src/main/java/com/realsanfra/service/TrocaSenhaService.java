
package com.realsanfra.service;

import com.realsanfra.config.UsuarioPrincipal;
import com.realsanfra.model.Usuario;
import com.realsanfra.repository.UsuarioRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
public class TrocaSenhaService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public TrocaSenhaService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void trocarSenha(
            String novaSenha,
            String confirmarSenha,
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof UsuarioPrincipal principal)) {

            throw new SecurityException("Sessão não autorizada.");
        }

        if (novaSenha == null || confirmarSenha == null
                || novaSenha.isBlank() || confirmarSenha.isBlank()) {

            throw new IllegalArgumentException(
                    "Preencha os dois campos de senha."
            );
        }

        if (!novaSenha.equals(confirmarSenha)) {
            throw new IllegalArgumentException(
                    "As senhas informadas não são iguais."
            );
        }

        int quantidadeCaracteres =
                novaSenha.codePointCount(0, novaSenha.length());

        if (quantidadeCaracteres < 8) {
            throw new IllegalArgumentException(
                    "A senha deve possuir pelo menos 8 caracteres."
            );
        }

        int tamanhoBytes =
                novaSenha.getBytes(StandardCharsets.UTF_8).length;

        if (tamanhoBytes > 72) {
            throw new IllegalArgumentException(
                    "A senha ultrapassa o limite permitido."
            );
        }

        Usuario usuario = usuarioRepository.findById(
                principal.getUsuario().getId()
        ).orElseThrow(() ->
                new IllegalArgumentException("Usuário não encontrado.")
        );

        if (!usuario.isTrocarSenhaObrigatorio()) {
            throw new IllegalStateException(
                    "Esta conta não precisa trocar a senha."
            );
        }

        String senhaCriptografada =
                passwordEncoder.encode(novaSenha);

        usuario.setSenha(senhaCriptografada);
        usuario.setTrocarSenhaObrigatorio(false);

        usuarioRepository.save(usuario);

        // Atualiza os dados do usuário na sessão atual.
        principal.getUsuario().setSenha(senhaCriptografada);
        principal.getUsuario().setTrocarSenhaObrigatorio(false);
    }
}
