package com.senai.reservasalas.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.senai.reservasalas.entity.Reserva;
import com.senai.reservasalas.entity.StatusReserva;

import java.time.LocalDateTime;

public record ReservaResponse(
        Long id,
        String responsavel,
        String emailResponsavel,
        Integer quantidadeParticipantes,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime dataHoraInicio,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime dataHoraFim,
        String finalidade,
        StatusReserva status,
        SalaResumoResponse sala
) {
    public static ReservaResponse from(Reserva reserva) {
        return new ReservaResponse(
                reserva.getId(),
                reserva.getResponsavel(),
                reserva.getEmailResponsavel(),
                reserva.getQuantidadeParticipantes(),
                reserva.getDataHoraInicio(),
                reserva.getDataHoraFim(),
                reserva.getFinalidade(),
                reserva.getStatus(),
                SalaResumoResponse.from(reserva.getSala()));
    }
}
