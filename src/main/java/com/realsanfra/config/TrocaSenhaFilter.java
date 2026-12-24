
package com.realsanfra.config;

import com.realsanfra.model.Usuario;
import com.realsanfra.repository.UsuarioRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.authentication.AuthenticationTrustResolver;
import org.springframework.security.authentication.AuthenticationTrustResolverImpl;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class TrocaSenhaFilter extends OncePerRequestFilter {

    private final UsuarioRepository usuarioRepository;

    private final AuthenticationTrustResolver trustResolver =
            new AuthenticationTrustResolverImpl();

    public TrocaSenhaFilter(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String caminho = request.getServletPath();

        boolean rotaPermitida =
                caminho.equals("/trocar-senha")
                        || caminho.equals("/logout")
                        || caminho.startsWith("/css/")
                        || caminho.startsWith("/js/")
                        || caminho.startsWith("/images/")
                        || caminho.equals("/favicon.ico");

        if (authentication == null
                || !authentication.isAuthenticated()
                || trustResolver.isAnonymous(authentication)
                || !(authentication.getPrincipal() instanceof UsuarioPrincipal principal)) {

            filterChain.doFilter(request, response);
            return;
        }

        // Consulta o estado atualizado da conta no banco.
        Long usuarioId = principal.getUsuario().getId();

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElse(null);

        // Conta inexistente: encerra a sessão.
        if (usuario == null) {

            SecurityContextHolder.clearContext();

            HttpSession session = request.getSession(false);

            if (session != null) {
                session.invalidate();
            }

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );

            return;
        }

        // Atualiza o estado da conta armazenado na sessão.
        principal.getUsuario().setTrocarSenhaObrigatorio(
                usuario.isTrocarSenhaObrigatorio()
        );

        // Obriga a troca quando a diretoria redefiniu a senha.
        if (usuario.isTrocarSenhaObrigatorio() && !rotaPermitida) {

            response.sendRedirect(
                    request.getContextPath() + "/trocar-senha"
            );

            return;
        }

        filterChain.doFilter(request, response);
    }
}
