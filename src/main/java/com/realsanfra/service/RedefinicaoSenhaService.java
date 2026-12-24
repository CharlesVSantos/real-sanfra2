
package com.realsanfra.service;

import com.realsanfra.model.Usuario;
import com.realsanfra.model.PerfilUsuario;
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

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new SecurityException("Acesso não autorizado.");
        }

        boolean autorizado = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMINISTRADOR")
                                || authority.getAuthority().equals("ROLE_DIRETORIA"));

        if (!autorizado) {
            throw new SecurityException("Você não tem permissão para redefinir senhas.");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Usuário não encontrado."));

        String senhaTemporaria = gerarSenhaAleatoria();

        usuario.setSenha(passwordEncoder.encode(senhaTemporaria));
        usuario.setTrocarSenhaObrigatorio(true);

        usuarioRepository.save(usuario);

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
