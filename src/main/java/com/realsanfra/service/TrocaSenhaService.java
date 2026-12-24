
package com.realsanfra.service;

import com.realsanfra.config.UsuarioPrincipal;
import com.realsanfra.model.Usuario;
import com.realsanfra.model.StatusCadastro;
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

        // 1. Validar autenticação
        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof UsuarioPrincipal principal)) {

            throw new SecurityException("Sessão não autorizada.");
        }

        // 2. Validar campos
        if (novaSenha == null || confirmarSenha == null
                || novaSenha.isBlank() || confirmarSenha.isBlank()) {

            throw new IllegalArgumentException(
                    "Preencha os dois campos de senha."
            );
        }

        // 3. Confirmar igualdade
        if (!novaSenha.equals(confirmarSenha)) {
            throw new IllegalArgumentException(
                    "As senhas informadas não são iguais."
            );
        }

        // 4. Validar tamanho mínimo
        int quantidadeCaracteres =
                novaSenha.codePointCount(0, novaSenha.length());

        if (quantidadeCaracteres < 8) {
            throw new IllegalArgumentException(
                    "A senha deve possuir pelo menos 8 caracteres."
            );
        }

        // 5. Validar limite do BCrypt
        int tamanhoBytes =
                novaSenha.getBytes(StandardCharsets.UTF_8).length;

        if (tamanhoBytes > 72) {
            throw new IllegalArgumentException(
                    "A senha ultrapassa o limite permitido."
            );
        }

        // 6. Buscar usuário atualizado no banco
        Long usuarioId = principal.getUsuario().getId();

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Usuário não encontrado.")
                );

        // 7. Validar situação da conta
        if (usuario.getStatus() != StatusCadastro.APROVADO) {
            throw new SecurityException(
                    "Sua conta não está autorizada a realizar esta operação."
            );
        }

        // 8. Confirmar que existe troca obrigatória
        if (!usuario.isTrocarSenhaObrigatorio()) {
            throw new IllegalStateException(
                    "Esta conta não precisa trocar a senha."
            );
        }

        // 9. Impedir reutilização da senha temporária
        if (passwordEncoder.matches(novaSenha, usuario.getSenha())) {
            throw new IllegalArgumentException(
                    "A nova senha deve ser diferente da senha temporária."
            );
        }

        // 10. Criptografar nova senha
        String senhaCriptografada =
                passwordEncoder.encode(novaSenha);

        usuario.setSenha(senhaCriptografada);
        usuario.setTrocarSenhaObrigatorio(false);

        usuarioRepository.save(usuario);

        // 11. Atualizar os dados do usuário na sessão
        principal.getUsuario().setSenha(senhaCriptografada);
        principal.getUsuario().setTrocarSenhaObrigatorio(false);
    }
}
