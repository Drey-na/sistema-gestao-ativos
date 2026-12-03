package com.sga.sistema.model.equipamento;

import java.time.LocalDateTime;

import org.hibernate.envers.Audited;

import com.sga.sistema.model.usuario.Usuario;

import jakarta.persistence.*;

// Representa um equipamento cadastrado e seu estado atual no sistema

@Audited 
@Entity
@Table(
    name = "equipamentos",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_equipamentos_numero_serie",
        columnNames = "numero_serie"
    )
)
public class Equipamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String tipo;

    @Column(nullable = false, length = 100)
    private String modelo;

    @Column(name = "numero_serie", length = 100)
    private String numeroSerie;

    @Column(length = 150)
    private String fornecedor;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_atual", nullable = false, length = 30)
    private EstadoEquipamento estadoAtual = EstadoEquipamento.EM_ESTOQUE;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tecnico_responsavel_id", nullable = false)
    private Usuario tecnicoResponsavel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_atual_id")
    private Usuario usuarioAtual;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    protected void aoCriar() {
        if (this.criadoEm == null) {
            this.criadoEm = LocalDateTime.now();
        }

        if (this.estadoAtual == null) {
            this.estadoAtual = EstadoEquipamento.EM_ESTOQUE;
        }
    }

    public Long getId() {
        return id;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getNumeroSerie() {
        return numeroSerie;
    }

    public void setNumeroSerie(String numeroSerie) {
        this.numeroSerie = numeroSerie;
    }

    public String getFornecedor() {
        return fornecedor;
    }

    public void setFornecedor(String fornecedor) {
        this.fornecedor = fornecedor;
    }

    public EstadoEquipamento getEstadoAtual() {
        return estadoAtual;
    }

    public void setEstadoAtual(EstadoEquipamento estadoAtual) {
        this.estadoAtual = estadoAtual;
    }

    public Usuario getTecnicoResponsavel() {
        return tecnicoResponsavel;
    }

    public void setTecnicoResponsavel(Usuario tecnicoResponsavel) {
        this.tecnicoResponsavel = tecnicoResponsavel;
    }

    public Usuario getUsuarioAtual() {
        return usuarioAtual;
    }

    public void setUsuarioAtual(Usuario usuarioAtual) {
        this.usuarioAtual = usuarioAtual;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}