
package com.realsanfra.controller;

import com.realsanfra.service.TrocaSenhaService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TrocaSenhaController {

    private final TrocaSenhaService trocaSenhaService;

    public TrocaSenhaController(TrocaSenhaService trocaSenhaService) {
        this.trocaSenhaService = trocaSenhaService;
    }

    @GetMapping("/trocar-senha")
    public String exibirFormulario(Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        return "trocar-senha";
    }

    @PostMapping("/trocar-senha")
    public String trocarSenha(
            @RequestParam String novaSenha,
            @RequestParam String confirmarSenha,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            if (authentication == null
                    || !authentication.isAuthenticated()) {
                return "redirect:/login";
            }

            trocaSenhaService.trocarSenha(
                    novaSenha,
                    confirmarSenha,
                    authentication
            );

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Senha alterada com sucesso! Você já pode utilizar o sistema."
            );

            return "redirect:/dashboard";

        } catch (IllegalArgumentException
                 | IllegalStateException
                 | SecurityException e) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    e.getMessage()
            );

            return "redirect:/trocar-senha";
        }
    }
}
