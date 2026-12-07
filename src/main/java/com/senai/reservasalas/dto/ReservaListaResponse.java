package com.senai.reservasalas.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.senai.reservasalas.entity.Reserva;
import com.senai.reservasalas.entity.StatusReserva;

import java.time.LocalDateTime;

/** Item da listagem de reservas: igual ao detalhe, mas a sala traz apenas id e nome. */
public record ReservaListaResponse(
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
        SalaIdNomeResponse sala
) {
    public static ReservaListaResponse from(Reserva reserva) {
        return new ReservaListaResponse(
                reserva.getId(),
                reserva.getResponsavel(),
                reserva.getEmailResponsavel(),
                reserva.getQuantidadeParticipantes(),
                reserva.getDataHoraInicio(),
                reserva.getDataHoraFim(),
                reserva.getFinalidade(),
                reserva.getStatus(),
                SalaIdNomeResponse.from(reserva.getSala()));
    }
}
