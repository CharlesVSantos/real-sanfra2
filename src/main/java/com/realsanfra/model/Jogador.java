
package com.realsanfra.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "jogadores")
public class Jogador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Vínculo entre o jogador e sua conta de acesso
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", unique = true)
    private Usuario usuario;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(length = 60)
    private String apelido;

    @Column(length = 40)
    private String posicao;

    private LocalDate dataNascimento;

    @Column(length = 20)
    private String telefone;

    @Column(length = 255)
    private String foto;

    private Integer gols = 0;

    private Integer assistencias = 0;

    private Integer jogosDisputados = 0;

    private Integer presencas = 0;

    @Column
    private Integer defesa = 0;

    @Column
    private Integer ataque = 0;

    @Column
    private Integer velocidade = 0;

    @Column
    private Integer habilidade = 0;

    // Construtor vazio exigido pelo JPA
    public Jogador() {
    }

    // Getters e Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getApelido() {
        return apelido;
    }

    public void setApelido(String apelido) {
        this.apelido = apelido;
    }

    public String getPosicao() {
        return posicao;
    }

    public void setPosicao(String posicao) {
        this.posicao = posicao;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public Integer getGols() {
        return gols;
    }

    public void setGols(Integer gols) {
        this.gols = gols;
    }

    public Integer getAssistencias() {
        return assistencias;
    }

    public void setAssistencias(Integer assistencias) {
        this.assistencias = assistencias;
    }

    public Integer getJogosDisputados() {
        return jogosDisputados;
    }

    public void setJogosDisputados(Integer jogosDisputados) {
        this.jogosDisputados = jogosDisputados;
    }

    public Integer getPresencas() {
        return presencas;
    }

    public void setPresencas(Integer presencas) {
        this.presencas = presencas;
    }

    public Integer getDefesa() {
        return defesa;
    }

    public void setDefesa(Integer defesa) {
        this.defesa = defesa;
    }

    public Integer getAtaque() {
        return ataque;
    }

    public void setAtaque(Integer ataque) {
        this.ataque = ataque;
    }

    public Integer getVelocidade() {
        return velocidade;
    }

    public void setVelocidade(Integer velocidade) {
        this.velocidade = velocidade;
    }

    public Integer getHabilidade() {
        return habilidade;
    }

    public void setHabilidade(Integer habilidade) {
        this.habilidade = habilidade;
    }

    public int getOverall() {
        int def = defesa != null ? defesa : 0;
        int atk = ataque != null ? ataque : 0;
        int vel = velocidade != null ? velocidade : 0;
        int hab = habilidade != null ? habilidade : 0;

        return (int) Math.round(
                (def + atk + vel + hab) / 4.0
        );
    }

    public String getCategoriaCarta() {
        int overall = getOverall();

        if (overall >= 85) {
            return "DIAMANTE";
        } else if (overall >= 75) {
            return "OURO";
        } else if (overall >= 65) {
            return "PRATA";
        } else {
            return "BRONZE";
        }
    }

    public String getClasseCarta() {
        return "carta-" + getCategoriaCarta().toLowerCase();
    }
}
