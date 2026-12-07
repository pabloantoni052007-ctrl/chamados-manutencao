package com.senai.reservasalas.dto;

import com.senai.reservasalas.entity.Reserva;
import com.senai.reservasalas.entity.StatusReserva;

public record ReservaCancelamentoResponse(Long id, String responsavel, StatusReserva status) {

    public static ReservaCancelamentoResponse from(Reserva reserva) {
        return new ReservaCancelamentoResponse(reserva.getId(), reserva.getResponsavel(), reserva.getStatus());
    }
}
