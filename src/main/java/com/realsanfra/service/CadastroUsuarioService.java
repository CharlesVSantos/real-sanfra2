
package com.realsanfra.service;

import com.realsanfra.model.PerfilUsuario;
import com.realsanfra.model.StatusCadastro;
import com.realsanfra.model.Usuario;
import com.realsanfra.repository.UsuarioRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

        // Validar campos obrigatórios
        if (nome == null || nome.isBlank()
                || email == null || email.isBlank()
                || nomeUsuario == null || nomeUsuario.isBlank()
                || senha == null || senha.isBlank()) {

            throw new IllegalArgumentException(
                    "Todos os campos são obrigatórios."
            );
        }

        nome = nome.trim();
        email = email.trim().toLowerCase(Locale.ROOT);
        nomeUsuario = nomeUsuario.trim().toLowerCase(Locale.ROOT);

        // Validar tamanho dos campos
        if (nome.length() > 150
                || email.length() > 100
                || nomeUsuario.length() > 50) {

            throw new IllegalArgumentException(
                    "Um ou mais campos ultrapassaram o tamanho permitido."
            );
        }

        // Validar senha
        if (senha.length() < 8 || senha.length() > 72) {
            throw new IllegalArgumentException(
                    "A senha deve ter entre 8 e 72 caracteres."
            );
        }

        // Verificar se o e-mail já está cadastrado
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "Este e-mail já está cadastrado."
            );
        }

        // Verificar se o nome de usuário já existe
        if (usuarioRepository.existsByNomeUsuarioIgnoreCase(nomeUsuario)) {
            throw new IllegalArgumentException(
                    "Este nome de usuário já está em uso."
            );
        }

        // Criar usuário
        Usuario usuario = new Usuario();

        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setNomeUsuario(nomeUsuario);

        // Criptografar senha antes de salvar
        usuario.setSenha(passwordEncoder.encode(senha));

        // Regras obrigatórias de segurança
        usuario.setPerfil(PerfilUsuario.JOGADOR);
        usuario.setStatus(StatusCadastro.PENDENTE);

        return usuarioRepository.save(usuario);
    }
}
