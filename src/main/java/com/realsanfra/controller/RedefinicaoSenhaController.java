
package com.realsanfra.controller;

import com.realsanfra.model.Usuario;
import com.realsanfra.repository.UsuarioRepository;
import com.realsanfra.service.RedefinicaoSenhaService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/diretoria/senhas")
@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'DIRETORIA')")
public class RedefinicaoSenhaController {

    private final UsuarioRepository usuarioRepository;
    private final RedefinicaoSenhaService redefinicaoSenhaService;

    public RedefinicaoSenhaController(
            UsuarioRepository usuarioRepository,
            RedefinicaoSenhaService redefinicaoSenhaService) {

        this.usuarioRepository = usuarioRepository;
        this.redefinicaoSenhaService = redefinicaoSenhaService;
    }

    @GetMapping
    public String listarUsuarios(Model model) {

        model.addAttribute(
                "usuarios",
                usuarioRepository.findByStatus(
                        com.realsanfra.model.StatusCadastro.APROVADO
                )
        );

        return "diretoria/senhas";
    }

    @PostMapping("/redefinir/{id}")
    public String redefinirSenha(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            String senhaTemporaria =
                    redefinicaoSenhaService.gerarSenhaTemporaria(
                            id,
                            authentication
                    );

            redirectAttributes.addFlashAttribute(
                    "senhaTemporaria",
                    senhaTemporaria
            );

            redirectAttributes.addFlashAttribute(
                    "mensagemSucesso",
                    "Senha temporária gerada com sucesso."
            );

        } catch (IllegalArgumentException |
                 IllegalStateException |
                 SecurityException e) {

            redirectAttributes.addFlashAttribute(
                    "mensagemErro",
                    e.getMessage()
            );
        }

        return "redirect:/diretoria/senhas";
    }
}

