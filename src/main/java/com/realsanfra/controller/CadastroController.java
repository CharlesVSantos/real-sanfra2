
package com.realsanfra.controller;

import com.realsanfra.service.CadastroUsuarioService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CadastroController {

    private final CadastroUsuarioService cadastroService;

    public CadastroController(CadastroUsuarioService cadastroService) {
        this.cadastroService = cadastroService;
    }

    // Exibe a página de cadastro
    @GetMapping("/cadastro")
    public String exibirCadastro() {
        return "cadastro";
    }

    // Recebe os dados do formulário
    @PostMapping("/cadastro")
    public String cadastrar(
            @RequestParam String nome,
            @RequestParam String email,
            @RequestParam String nomeUsuario,
            @RequestParam String senha,
            @RequestParam String confirmarSenha,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            // Verifica se as senhas coincidem
            if (!senha.equals(confirmarSenha)) {

                model.addAttribute(
                        "erro", "As senhas informadas não coincidem."
                );

                return "cadastro";
            }

            cadastroService.cadastrar(
                    nome,
                    email,
                    nomeUsuario,
                    senha
            );

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Cadastro realizado! Aguarde a aprovação da diretoria."
            );

            return "redirect:/login";

        } catch (IllegalArgumentException e) {

            model.addAttribute("erro", e.getMessage());

            model.addAttribute("nome", nome);
            model.addAttribute("email", email);
            model.addAttribute("nomeUsuario", nomeUsuario);

            return "cadastro";

        } catch (DataIntegrityViolationException e) {

            model.addAttribute(
                    "erro",
                    "Não foi possível concluir o cadastro. "
                            + "Verifique se o e-mail ou usuário já estão cadastrados."
            );

            model.addAttribute("nome", nome);
            model.addAttribute("email", email);
            model.addAttribute("nomeUsuario", nomeUsuario);

            return "cadastro";
        }
    }
}

