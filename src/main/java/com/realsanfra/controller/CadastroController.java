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
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String nomeUsuario,
            @RequestParam(required = false) String senha,
            @RequestParam(required = false) String confirmarSenha,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Verifica se as senhas foram preenchidas
        if (senha == null || senha.isBlank()
                || confirmarSenha == null || confirmarSenha.isBlank()) {

            model.addAttribute(
                    "erro",
                    "Preencha os dois campos de senha."
            );

            adicionarDadosFormulario(model, nome, email, nomeUsuario);

            return "cadastro";
        }

        // Verifica se as senhas coincidem
        if (!senha.equals(confirmarSenha)) {

            model.addAttribute(
                    "erro",
                    "As senhas informadas não coincidem."
            );

            adicionarDadosFormulario(model, nome, email, nomeUsuario);

            return "cadastro";
        }

        try {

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

            adicionarDadosFormulario(model, nome, email, nomeUsuario);

            return "cadastro";

        } catch (DataIntegrityViolationException e) {

            model.addAttribute(
                    "erro",
                    "Não foi possível concluir o cadastro. "
                            + "Verifique se o e-mail ou usuário já estão cadastrados."
            );

            adicionarDadosFormulario(model, nome, email, nomeUsuario);

            return "cadastro";
        }
    }

    // Recupera somente os dados que podem ser reapresentados.
    // Nunca devolve senhas ao formulário.
    private void adicionarDadosFormulario(
            Model model,
            String nome,
            String email,
            String nomeUsuario) {

        model.addAttribute("nome", nome);
        model.addAttribute("email", email);
        model.addAttribute("nomeUsuario", nomeUsuario);
    }
}
