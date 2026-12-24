
package com.realsanfra.controller;

import com.realsanfra.model.Jogador;
import com.realsanfra.repository.JogadorRepository;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Controller
@RequestMapping("/jogadores")
public class JogadorController {

    private final JogadorRepository jogadorRepository;

    private final Path pastaFotos = Path.of("uploads", "jogadores")
            .toAbsolutePath()
            .normalize();

    public JogadorController(JogadorRepository jogadorRepository) {
        this.jogadorRepository = jogadorRepository;
    }

    // LISTAR JOGADORES
    // Permitido para qualquer usuário autenticado.
    @GetMapping
    public String listar(Model model) {

        model.addAttribute("jogadores", jogadorRepository.findAll());

        return "jogadores";
    }

    // ABRIR CADASTRO
    // Somente ADMINISTRADOR e DIRETORIA.
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'DIRETORIA')")
    @GetMapping("/novo")
    public String novo(Model model) {

        model.addAttribute("jogador", new Jogador());

        return "cadastro-jogador";
    }

    // SALVAR OU EDITAR JOGADOR
    // Somente ADMINISTRADOR e DIRETORIA.
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'DIRETORIA')")
    @PostMapping("/salvar")
    public String salvar(
            @ModelAttribute Jogador jogador,
            @RequestParam(value = "fotoArquivo", required = false)
            MultipartFile fotoArquivo) throws IOException {

        // VALIDAR ATRIBUTOS
        if (!notaValida(jogador.getDefesa())
                || !notaValida(jogador.getAtaque())
                || !notaValida(jogador.getVelocidade())
                || !notaValida(jogador.getHabilidade())) {

            throw new IllegalArgumentException(
                    "Os atributos devem ter notas entre 0 e 99."
            );
        }

        Jogador jogadorSalvo;

        // VERIFICAR SE É UMA EDIÇÃO
        if (jogador.getId() != null) {

            jogadorSalvo = jogadorRepository.findById(jogador.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Jogador não encontrado: " + jogador.getId()
                    ));

        } else {

            // Cria um objeto novo sem aceitar campos adicionais
            // enviados diretamente pelo formulário.
            jogadorSalvo = new Jogador();
        }

        // ATUALIZAR SOMENTE OS CAMPOS PERMITIDOS
        jogadorSalvo.setNome(jogador.getNome());
        jogadorSalvo.setApelido(jogador.getApelido());
        jogadorSalvo.setPosicao(jogador.getPosicao());
        jogadorSalvo.setDataNascimento(jogador.getDataNascimento());
        jogadorSalvo.setTelefone(jogador.getTelefone());

        // ATUALIZAR ATRIBUTOS ESPORTIVOS
        jogadorSalvo.setDefesa(jogador.getDefesa());
        jogadorSalvo.setAtaque(jogador.getAtaque());
        jogadorSalvo.setVelocidade(jogador.getVelocidade());
        jogadorSalvo.setHabilidade(jogador.getHabilidade());

        // ATUALIZAR FOTO, SE UMA NOVA FOR ENVIADA
        if (fotoArquivo != null && !fotoArquivo.isEmpty()) {

            String tipo = fotoArquivo.getContentType();

            if (tipo == null || !(
                    tipo.equals("image/jpeg")
                            || tipo.equals("image/png")
                            || tipo.equals("image/webp"))) {

                throw new IllegalArgumentException(
                        "Envie uma imagem JPG, PNG ou WEBP."
                );
            }

            Files.createDirectories(pastaFotos);

            String extensao = switch (tipo) {
                case "image/jpeg" -> ".jpg";
                case "image/png" -> ".png";
                case "image/webp" -> ".webp";
                default -> throw new IllegalArgumentException(
                        "Formato inválido."
                );
            };

            String nomeArquivo = UUID.randomUUID() + extensao;

            Path destino = pastaFotos.resolve(nomeArquivo).normalize();

            if (!destino.startsWith(pastaFotos)) {
                throw new IllegalArgumentException(
                        "Caminho de arquivo inválido."
                );
            }

            fotoArquivo.transferTo(destino);

            jogadorSalvo.setFoto("jogadores/" + nomeArquivo);
        }

        // SALVAR NO BANCO
        jogadorRepository.save(jogadorSalvo);

        return "redirect:/jogadores";
    }

    // EDITAR JOGADOR
    // Somente ADMINISTRADOR e DIRETORIA.
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'DIRETORIA')")
    @GetMapping("/editar/{id}")
    public String editar(
            @PathVariable Long id,
            Model model) {

        Jogador jogador = jogadorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Jogador não encontrado: " + id
                ));

        model.addAttribute("jogador", jogador);

        return "cadastro-jogador";
    }

    // EXCLUIR JOGADOR
    // Somente ADMINISTRADOR e DIRETORIA.
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'DIRETORIA')")
    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id) {

        if (!jogadorRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Jogador não encontrado: " + id
            );
        }

        jogadorRepository.deleteById(id);

        return "redirect:/jogadores";
    }

    // VISUALIZAR PERFIL
    // Permitido para qualquer usuário autenticado.
    @GetMapping("/perfil/{id}")
    public String perfil(
            @PathVariable Long id,
            Model model) {

        Jogador jogador = jogadorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Jogador não encontrado: " + id
                ));

        model.addAttribute("jogador", jogador);

        return "perfil-jogador";
    }

    // VALIDAR NOTAS DE 0 A 99
    private boolean notaValida(Integer nota) {

        return nota != null && nota >= 0 && nota <= 99;
    }
}
