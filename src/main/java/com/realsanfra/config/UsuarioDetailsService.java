
package com.realsanfra.config;

import com.realsanfra.model.Usuario;
import com.realsanfra.repository.UsuarioRepository;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String nomeUsuario)
            throws UsernameNotFoundException {

        if (nomeUsuario == null || nomeUsuario.isBlank()) {
            throw new UsernameNotFoundException(
                    "Usuário ou senha inválidos."
            );
        }

        String nomeNormalizado =
                nomeUsuario.trim().toLowerCase(Locale.ROOT);

        Usuario usuario = usuarioRepository
                .findByNomeUsuario(nomeNormalizado)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Usuário ou senha inválidos."
                        )
                );

        return new UsuarioPrincipal(usuario);
    }
}
