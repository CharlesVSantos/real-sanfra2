package com.realsanfra.controller;

import com.realsanfra.model.StatusCadastro;
import com.realsanfra.model.Usuario;
import com.realsanfra.service.AprovacaoUsuarioService;
import com.realsanfra.repository.UsuarioRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/diretoria/aprovacoes")
@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'DIRETORIA')")
public class AprovacaoController {

    private final UsuarioRepository usuarioRepository;
    private final AprovacaoUsuarioService aprovacaoService;

    public AprovacaoController(
            UsuarioRepository usuarioRepository,
            AprovacaoUsuarioService aprovacaoService) {

        this.usuarioRepository = usuarioRepository;
        this.aprovacaoService = aprovacaoService;
    }

    // Lista somente os cadastros pendentes
    @GetMapping
    public String listarPendentes(Model model) {

        List<Usuario> pendentes =
                usuarioRepository.findByStatus(StatusCadastro.PENDENTE);

        model.addAttribute("pendentes", pendentes);

        return "diretoria/aprovacoes";
    }

    // Aprova um cadastro
    @PostMapping("/{id}/aprovar")
    public String aprovar(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            aprovacaoService.decidirCadastro(
                    id,
                    StatusCadastro.APROVADO,
                    authentication
            );

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Cadastro aprovado com sucesso!"
            );

        } catch (SecurityException e) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    e.getMessage()
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    e.getMessage()
            );
        }

        return "redirect:/diretoria/aprovacoes";
    }

    // Rejeita um cadastro
    @PostMapping("/{id}/rejeitar")
    public String rejeitar(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            aprovacaoService.decidirCadastro(
                    id,
                    StatusCadastro.REJEITADO,
                    authentication
            );

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Cadastro rejeitado."
            );

        } catch (SecurityException e) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    e.getMessage()
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    e.getMessage()
            );
        }

        return "redirect:/diretoria/aprovacoes";
    }
}
