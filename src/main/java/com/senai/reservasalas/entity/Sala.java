package com.senai.reservasalas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sala")
public class Sala {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 150)
    private String localizacao;

    @Column(nullable = false)
    private Integer capacidade;

    @Column(nullable = false)
    private Boolean ativa;

    // Lado inverso do relacionamento (uma sala possui várias reservas); não é exposto pela API
    @OneToMany(mappedBy = "sala")
    private List<Reserva> reservas = new ArrayList<>();

    protected Sala() {
    }

    public Sala(String nome, String localizacao, Integer capacidade, Boolean ativa) {
        this.nome = nome;
        this.localizacao = localizacao;
        this.capacidade = capacidade;
        this.ativa = ativa;
    }

    public boolean isAtiva() {
        return Boolean.TRUE.equals(ativa);
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getLocalizacao() {
        return localizacao;
    }

    public Integer getCapacidade() {
        return capacidade;
    }

    public Boolean getAtiva() {
        return ativa;
    }
}
