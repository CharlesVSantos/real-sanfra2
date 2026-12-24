
package com.realsanfra.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class TrocaSenhaFilter extends OncePerRequestFilter {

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

        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof UsuarioPrincipal principal
                && principal.getUsuario().isTrocarSenhaObrigatorio()
                && !rotaPermitida) {

            response.sendRedirect(
                    request.getContextPath() + "/trocar-senha"
            );

            return;
        }

        filterChain.doFilter(request, response);
    }
}
