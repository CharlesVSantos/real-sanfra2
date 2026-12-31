package com.realsanfra.controller;

import com.realsanfra.config.UsuarioPrincipal;
import com.realsanfra.model.Jogador;
import com.realsanfra.model.Usuario;
import com.realsanfra.model.StatusCadastro;
import com.realsanfra.repository.JogadorRepository;
import com.realsanfra.repository.UsuarioRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Controller
@RequestMapping("/jogadores")
public class JogadorController {

    private static final long TAMANHO_MAXIMO = 5L * 1024 * 1024;

    private final JogadorRepository jogadorRepository;
    private final UsuarioRepository usuarioRepository;

    private final Path pastaFotos = Path.of("uploads", "jogadores")
            .toAbsolutePath()
            .normalize();

    public JogadorController(
            JogadorRepository jogadorRepository,
            UsuarioRepository usuarioRepository) {

        this.jogadorRepository = jogadorRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // LISTAR JOGADORES
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'DIRETORIA', 'JOGADOR')")
    @GetMapping
    public String listar(Model model) {

        model.addAttribute("jogadores", jogadorRepository.findAll());

        return "jogadores";
    }

    // ABRIR CADASTRO
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'DIRETORIA')")
    @GetMapping("/novo")
    public String novo(Model model) {

        model.addAttribute("jogador", new Jogador());

        return "cadastro-jogador";
    }

    // SALVAR OU EDITAR JOGADOR PELA DIRETORIA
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

        // BUSCAR JOGADOR EXISTENTE OU CRIAR NOVO
        if (jogador.getId() != null) {

            jogadorSalvo = jogadorRepository.findById(jogador.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Jogador não encontrado: " + jogador.getId()
                    ));

        } else {

            jogadorSalvo = new Jogador();
        }

        String fotoAntiga = jogadorSalvo.getFoto();

        // ATUALIZAR CAMPOS PESSOAIS
        jogadorSalvo.setNome(jogador.getNome());
        jogadorSalvo.setApelido(jogador.getApelido());
        jogadorSalvo.setPosicao(jogador.getPosicao());
        jogadorSalvo.setDataNascimento(jogador.getDataNascimento());
        jogadorSalvo.setTelefone(jogador.getTelefone());

        // ATUALIZAR ATRIBUTOS ADMINISTRATIVOS
        jogadorSalvo.setDefesa(jogador.getDefesa());
        jogadorSalvo.setAtaque(jogador.getAtaque());
        jogadorSalvo.setVelocidade(jogador.getVelocidade());
        jogadorSalvo.setHabilidade(jogador.getHabilidade());

        Path novaFoto = processarFoto(fotoArquivo, jogadorSalvo);

        try {

            jogadorRepository.save(jogadorSalvo);

        } catch (RuntimeException e) {

            if (novaFoto != null) {
                Files.deleteIfExists(novaFoto);
            }

            throw e;
        }

        // REMOVER FOTO ANTIGA DEPOIS DE SALVAR
        if (novaFoto != null && fotoAntiga != null) {
            removerFoto(fotoAntiga);
        }

        return "redirect:/jogadores";
    }

    // ABRIR O PERFIL DO PRÓPRIO USUÁRIO
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'DIRETORIA', 'JOGADOR')")
    @GetMapping("/meu-perfil")
    public String meuPerfil(
            Authentication authentication,
            Model model) {

        Jogador jogador = buscarJogadorAutenticado(authentication);

        model.addAttribute("jogador", jogador);

        return "meu-perfil-jogador";
    }

    // SALVAR ALTERAÇÕES DO PRÓPRIO PERFIL
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'DIRETORIA', 'JOGADOR')")
    @PostMapping("/meu-perfil")
    public String salvarMeuPerfil(
            Authentication authentication,
            @ModelAttribute Jogador dados,
            @RequestParam(value = "fotoArquivo", required = false)
            MultipartFile fotoArquivo) throws IOException {

        // LOCALIZAR O JOGADOR PELA CONTA AUTENTICADA
        Jogador jogador = buscarJogadorAutenticado(authentication);

        String fotoAntiga = jogador.getFoto();

        // ATUALIZAR SOMENTE OS DADOS PESSOAIS PERMITIDOS
        jogador.setNome(dados.getNome());
        jogador.setApelido(dados.getApelido());
        jogador.setTelefone(dados.getTelefone());
        jogador.setDataNascimento(dados.getDataNascimento());
        jogador.setPosicao(dados.getPosicao());

        // PROCESSAR FOTO, SE UMA NOVA FOR ENVIADA
        Path novaFoto = processarFoto(fotoArquivo, jogador);

        try {

            jogadorRepository.save(jogador);

        } catch (RuntimeException e) {

            // SE O BANCO FALHAR, REMOVER A FOTO NOVA
            if (novaFoto != null) {
                Files.deleteIfExists(novaFoto);
            }

            throw e;
        }

        // REMOVER FOTO ANTIGA DEPOIS DE SALVAR
        if (novaFoto != null && fotoAntiga != null) {
            removerFoto(fotoAntiga);
        }

        return "redirect:/jogadores/meu-perfil";
    }

    // LOCALIZAR O JOGADOR DA CONTA AUTENTICADA
    private Jogador buscarJogadorAutenticado(
            Authentication authentication) {

        if (authentication == null
                || !(authentication.getPrincipal()
                instanceof UsuarioPrincipal principal)) {

            throw new AccessDeniedException(
                    "Não foi possível identificar o usuário autenticado."
            );
        }

        Long usuarioId = principal.getUsuario().getId();

        if (usuarioId == null) {
            throw new AccessDeniedException(
                    "A conta autenticada não possui um identificador válido."
            );
        }

        // RECARREGAR A CONTA DIRETAMENTE DO BANCO
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new AccessDeniedException(
                        "Usuário não encontrado."
                ));

        // CONFIRMAR QUE A CONTA ESTÁ APROVADA
        if (usuario.getStatus() != StatusCadastro.APROVADO) {
            throw new AccessDeniedException(
                    "Sua conta não está aprovada."
            );
        }

        if (usuario.getPerfil() == null) {
            throw new AccessDeniedException(
                    "O perfil da conta não foi definido."
            );
        }

        // BUSCAR O JOGADOR VINCULADO A ESSA CONTA
        return jogadorRepository.findByUsuario_Id(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Sua conta ainda não está vinculada a um jogador. "
                                + "Entre em contato com a diretoria."
                ));
    }

    // PROCESSAR FOTO
    private Path processarFoto(
            MultipartFile fotoArquivo,
            Jogador jogador) throws IOException {

        if (fotoArquivo == null || fotoArquivo.isEmpty()) {
            return null;
        }

        validarImagem(fotoArquivo);

        Files.createDirectories(pastaFotos);

        String tipo = identificarImagem(fotoArquivo);

        String extensao = switch (tipo) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> throw new IllegalArgumentException(
                    "Formato de imagem não permitido."
            );
        };

        String nomeArquivo = UUID.randomUUID() + extensao;

        Path novaFoto = pastaFotos.resolve(nomeArquivo).normalize();

        if (!novaFoto.startsWith(pastaFotos)) {
            throw new IllegalArgumentException(
                    "Caminho de arquivo inválido."
            );
        }

        fotoArquivo.transferTo(novaFoto);

        jogador.setFoto("jogadores/" + nomeArquivo);

        return novaFoto;
    }

    // VALIDAR TAMANHO E CONTEÚDO DA IMAGEM
    private void validarImagem(MultipartFile arquivo) throws IOException {

        if (arquivo.getSize() > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException(
                    "A imagem não pode ultrapassar 5 MB."
            );
        }

        if (arquivo.getSize() < 12) {
            throw new IllegalArgumentException(
                    "O arquivo enviado não é uma imagem válida."
            );
        }

        identificarImagem(arquivo);
    }

    // IDENTIFICAR FORMATO PELA ASSINATURA DO ARQUIVO
    private String identificarImagem(MultipartFile arquivo)
            throws IOException {

        byte[] assinatura;

        try (InputStream input = arquivo.getInputStream()) {
            assinatura = input.readNBytes(12);
        }

        // JPEG: FF D8 FF
        boolean jpeg =
                assinatura.length >= 3
                        && (assinatura[0] & 0xFF) == 0xFF
                        && (assinatura[1] & 0xFF) == 0xD8
                        && (assinatura[2] & 0xFF) == 0xFF;

        // PNG: 89 50 4E 47 0D 0A 1A 0A
        boolean png =
                assinatura.length >= 8
                        && (assinatura[0] & 0xFF) == 0x89
                        && assinatura[1] == 0x50
                        && assinatura[2] == 0x4E
                        && assinatura[3] == 0x47
                        && assinatura[4] == 0x0D
                        && assinatura[5] == 0x0A
                        && assinatura[6] == 0x1A
                        && assinatura[7] == 0x0A;

        // WEBP: RIFF....WEBP
        boolean webp =
                assinatura.length >= 12
                        && assinatura[0] == 0x52
                        && assinatura[1] == 0x49
                        && assinatura[2] == 0x46
                        && assinatura[3] == 0x46
                        && assinatura[8] == 0x57
                        && assinatura[9] == 0x45
                        && assinatura[10] == 0x42
                        && assinatura[11] == 0x50;

        if (jpeg) {
            validarImagemDecodificavel(arquivo);
            return "image/jpeg";
        }

        if (png) {
            validarImagemDecodificavel(arquivo);
            return "image/png";
        }

        if (webp) {
            return "image/webp";
        }

        throw new IllegalArgumentException(
                "Envie uma imagem JPG, PNG ou WEBP válida."
        );
    }

    // VERIFICAR SE JPEG OU PNG PODE SER DECODIFICADO
    private void validarImagemDecodificavel(MultipartFile arquivo)
            throws IOException {

        BufferedImage imagem;

        try (InputStream input = arquivo.getInputStream()) {
            imagem = ImageIO.read(input);
        }

        if (imagem == null) {
            throw new IllegalArgumentException(
                    "O conteúdo do arquivo não é uma imagem válida."
            );
        }
    }

    // EDITAR JOGADOR PELA DIRETORIA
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
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'DIRETORIA')")
    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id) throws IOException {

        Jogador jogador = jogadorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Jogador não encontrado: " + id
                ));

        String foto = jogador.getFoto();

        jogadorRepository.delete(jogador);

        if (foto != null) {
            removerFoto(foto);
        }

        return "redirect:/jogadores";
    }

    // VISUALIZAR PERFIL DE UM JOGADOR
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

    // REMOVER SOMENTE ARQUIVOS DA PASTA DE FOTOS
    private void removerFoto(String caminhoFoto) throws IOException {

        if (!caminhoFoto.startsWith("jogadores/")) {
            return;
        }

        String nomeArquivo =
                caminhoFoto.substring("jogadores/".length());

        if (nomeArquivo.isBlank()
                || nomeArquivo.contains("/")
                || nomeArquivo.contains("\\")
                || nomeArquivo.equals(".")
                || nomeArquivo.equals("..")) {

            return;
        }

        Path arquivo = pastaFotos.resolve(nomeArquivo).normalize();

        if (arquivo.startsWith(pastaFotos)) {
            Files.deleteIfExists(arquivo);
        }
    }

    // VALIDAR NOTAS DE 0 A 99
    private boolean notaValida(Integer nota) {

        return nota != null && nota >= 0 && nota <= 99;
    }
}