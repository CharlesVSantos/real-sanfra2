
package com.realsanfra.config;

import com.realsanfra.model.Usuario;
import com.realsanfra.repository.UsuarioRepository;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String nomeUsuario)
            throws UsernameNotFoundException {

        Usuario usuario = usuarioRepository
                .findByNomeUsuario(nomeUsuario.toLowerCase().trim())
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Usuário ou senha inválidos."
                        )
                );

        return new UsuarioPrincipal(usuario);
    }
}
