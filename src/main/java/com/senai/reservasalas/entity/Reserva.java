package com.senai.reservasalas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "reserva")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String responsavel;

    @Column(name = "email_responsavel", nullable = false, length = 150)
    private String emailResponsavel;

    @Column(name = "quantidade_participantes", nullable = false)
    private Integer quantidadeParticipantes;

    @Column(name = "data_hora_inicio", nullable = false)
    private LocalDateTime dataHoraInicio;

    @Column(name = "data_hora_fim", nullable = false)
    private LocalDateTime dataHoraFim;

    @Column(nullable = false, length = 255)
    private String finalidade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusReserva status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sala_id", nullable = false)
    private Sala sala;

    protected Reserva() {
    }

    /** Cria uma nova reserva; o status inicial é sempre AGENDADA. */
    public Reserva(String responsavel, String emailResponsavel, Integer quantidadeParticipantes,
                   LocalDateTime dataHoraInicio, LocalDateTime dataHoraFim, String finalidade, Sala sala) {
        atualizarDados(responsavel, emailResponsavel, quantidadeParticipantes,
                dataHoraInicio, dataHoraFim, finalidade, sala);
        this.status = StatusReserva.AGENDADA;
    }

    /** Substitui os dados editáveis, preservando id e status. */
    public void atualizarDados(String responsavel, String emailResponsavel, Integer quantidadeParticipantes,
                               LocalDateTime dataHoraInicio, LocalDateTime dataHoraFim, String finalidade, Sala sala) {
        this.responsavel = responsavel;
        this.emailResponsavel = emailResponsavel;
        this.quantidadeParticipantes = quantidadeParticipantes;
        this.dataHoraInicio = dataHoraInicio;
        this.dataHoraFim = dataHoraFim;
        this.finalidade = finalidade;
        this.sala = sala;
    }

    public void cancelar() {
        this.status = StatusReserva.CANCELADA;
    }

    public Long getId() {
        return id;
    }

    public String getResponsavel() {
        return responsavel;
    }

    public String getEmailResponsavel() {
        return emailResponsavel;
    }

    public Integer getQuantidadeParticipantes() {
        return quantidadeParticipantes;
    }

    public LocalDateTime getDataHoraInicio() {
        return dataHoraInicio;
    }

    public LocalDateTime getDataHoraFim() {
        return dataHoraFim;
    }

    public String getFinalidade() {
        return finalidade;
    }

    public StatusReserva getStatus() {
        return status;
    }

    public Sala getSala() {
        return sala;
    }
}
