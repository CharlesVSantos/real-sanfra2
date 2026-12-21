
package com.realsanfra.service;

import com.realsanfra.model.PerfilUsuario;
import com.realsanfra.model.StatusCadastro;
import com.realsanfra.model.Usuario;
import com.realsanfra.repository.UsuarioRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class CadastroUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public CadastroUsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario cadastrar(
            String nome,
            String email,
            String nomeUsuario,
            String senha) {

        // 1. Validar campos obrigatórios
        if (nome == null || nome.isBlank()
                || email == null || email.isBlank()
                || nomeUsuario == null || nomeUsuario.isBlank()
                || senha == null || senha.isBlank()) {

            throw new IllegalArgumentException(
                    "Todos os campos são obrigatórios."
            );
        }

        // 2. Normalizar informações
        nome = nome.trim();
        email = email.trim().toLowerCase(Locale.ROOT);
        nomeUsuario = nomeUsuario.trim().toLowerCase(Locale.ROOT);

        // 3. Validar tamanho
        if (nome.length() > 150
                || email.length() > 100
                || nomeUsuario.length() > 50) {

            throw new IllegalArgumentException(
                    "Um ou mais campos ultrapassaram o tamanho permitido."
            );
        }

        // 4. Validar formato do e-mail
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalArgumentException(
                    "Informe um endereço de e-mail válido."
            );
        }

        // 5. Validar nome de usuário
        if (!nomeUsuario.matches("^[a-z0-9._-]{3,50}$")) {

            throw new IllegalArgumentException(
                    "O usuário deve ter entre 3 e 50 caracteres. "
                            + "Utilize letras, números, ponto, hífen ou underline."
            );
        }

        // 6. Validar senha por quantidade de caracteres
        int quantidadeCaracteres = senha.codePointCount(
                0, senha.length()
        );

        if (quantidadeCaracteres < 8) {

            throw new IllegalArgumentException(
                    "A senha deve possuir pelo menos 8 caracteres."
            );
        }

        // 7. Validar limite de bytes do BCrypt
        int tamanhoSenhaBytes = senha.getBytes(
                StandardCharsets.UTF_8
        ).length;

        if (tamanhoSenhaBytes > 72) {

            throw new IllegalArgumentException(
                    "A senha ultrapassa o limite permitido."
            );
        }

        // 8. Verificar e-mail duplicado
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {

            throw new IllegalArgumentException(
                    "Este e-mail já está cadastrado."
            );
        }

        // 9. Verificar usuário duplicado
        if (usuarioRepository.existsByNomeUsuarioIgnoreCase(nomeUsuario)) {

            throw new IllegalArgumentException(
                    "Este nome de usuário já está em uso."
            );
        }

        // 10. Criar usuário
        Usuario usuario = new Usuario();

        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setNomeUsuario(nomeUsuario);

        // Criptografar senha
        usuario.setSenha(passwordEncoder.encode(senha));

        // Regras obrigatórias de segurança
        usuario.setPerfil(PerfilUsuario.JOGADOR);
        usuario.setStatus(StatusCadastro.PENDENTE);

        return usuarioRepository.save(usuario);
    }
}
