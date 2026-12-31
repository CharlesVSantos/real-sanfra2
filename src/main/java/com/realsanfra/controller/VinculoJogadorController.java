package com.realsanfra.controller;

import com.realsanfra.model.PerfilUsuario;
import com.realsanfra.model.StatusCadastro;
import com.realsanfra.repository.JogadorRepository;
import com.realsanfra.repository.UsuarioRepository;
import com.realsanfra.service.VinculoJogadorService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/diretoria/vinculos")
@PreAuthorize("hasAnyRole('ADMINISTRADOR', 'DIRETORIA')")
public class VinculoJogadorController {

    private final UsuarioRepository usuarioRepository;
    private final JogadorRepository jogadorRepository;
    private final VinculoJogadorService vinculoJogadorService;

    public VinculoJogadorController(
            UsuarioRepository usuarioRepository,
            JogadorRepository jogadorRepository,
            VinculoJogadorService vinculoJogadorService) {

        this.usuarioRepository = usuarioRepository;
        this.jogadorRepository = jogadorRepository;
        this.vinculoJogadorService = vinculoJogadorService;
    }

    @GetMapping
    public String listar(Model model) {

        model.addAttribute(
                "usuarios",
                usuarioRepository.findByStatusAndPerfilInAndJogadorIsNull(
                        StatusCadastro.APROVADO,
                        List.of(
                                PerfilUsuario.JOGADOR,
                                PerfilUsuario.DIRETORIA,
                                PerfilUsuario.ADMINISTRADOR
                        )
                )
        );

        model.addAttribute(
                "jogadores",
                jogadorRepository.findByUsuarioIsNull()
        );

        return "diretoria/vinculos";
    }

    @PostMapping("/vincular")
    public String vincular(
            @RequestParam Long usuarioId,
            @RequestParam Long jogadorId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            vinculoJogadorService.vincular(
                    usuarioId,
                    jogadorId,
                    authentication
            );

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Conta associada ao jogador com sucesso!"
            );

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    "Não foi possível concluir o vínculo. "
                            + "A conta ou o jogador pode já estar associado."
            );

        } catch (IllegalArgumentException
                 | IllegalStateException
                 | SecurityException e) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    e.getMessage()
            );
        }

        return "redirect:/diretoria/vinculos";
    }
}
