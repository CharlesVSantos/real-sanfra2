
package com.realsanfra.config;

import com.realsanfra.model.PerfilUsuario;
import com.realsanfra.model.StatusCadastro;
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

        // Rotas liberadas durante a troca obrigatória de senha.
        boolean rotaPermitida =
                caminho.equals("/trocar-senha")
                        || caminho.equals("/logout")
                        || caminho.startsWith("/css/")
                        || caminho.startsWith("/js/")
                        || caminho.startsWith("/images/")
                        || caminho.equals("/favicon.ico");

        // Ignora usuários não autenticados ou anônimos.
        if (authentication == null
                || !authentication.isAuthenticated()
                || trustResolver.isAnonymous(authentication)
                || !(authentication.getPrincipal()
                instanceof UsuarioPrincipal principal)) {

            filterChain.doFilter(request, response);
            return;
        }

        // Recupera o usuário associado à sessão.
        Usuario usuarioSessao = principal.getUsuario();

        if (usuarioSessao == null || usuarioSessao.getId() == null) {
            encerrarSessao(request, response);
            return;
        }

        // Consulta os dados atualizados diretamente no banco.
        Long usuarioId = usuarioSessao.getId();

        Usuario usuarioBanco = usuarioRepository.findById(usuarioId)
                .orElse(null);

        // Se a conta não existir mais, encerra a sessão.
        if (usuarioBanco == null) {
            encerrarSessao(request, response);
            return;
        }

        // Se a conta não estiver aprovada, encerra a sessão.
        if (usuarioBanco.getStatus() != StatusCadastro.APROVADO) {
            encerrarSessao(request, response);
            return;
        }

        // Verifica se o perfil foi alterado desde o login.
        PerfilUsuario perfilSessao = usuarioSessao.getPerfil();
        PerfilUsuario perfilBanco = usuarioBanco.getPerfil();

        if (perfilBanco == null || perfilSessao != perfilBanco) {
            encerrarSessao(request, response);
            return;
        }

        // Atualiza informações da conta armazenadas na sessão.
        usuarioSessao.setStatus(usuarioBanco.getStatus());

        usuarioSessao.setTrocarSenhaObrigatorio(
                usuarioBanco.isTrocarSenhaObrigatorio()
        );

        // Obriga a troca quando a diretoria redefiniu a senha.
        if (usuarioBanco.isTrocarSenhaObrigatorio()
                && !rotaPermitida) {

            response.sendRedirect(
                    request.getContextPath() + "/trocar-senha"
            );

            return;
        }

        filterChain.doFilter(request, response);
    }

    // Encerra completamente a sessão do usuário.
    private void encerrarSessao(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        SecurityContextHolder.clearContext();

        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        response.sendRedirect(
                request.getContextPath() + "/login"
        );
    }
}
