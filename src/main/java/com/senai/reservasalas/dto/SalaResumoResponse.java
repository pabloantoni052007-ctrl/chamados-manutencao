package com.senai.reservasalas.dto;

import com.senai.reservasalas.entity.Sala;

/** Sala aninhada na resposta detalhada de reserva. */
public record SalaResumoResponse(Long id, String nome, String localizacao) {

    public static SalaResumoResponse from(Sala sala) {
        return new SalaResumoResponse(sala.getId(), sala.getNome(), sala.getLocalizacao());
    }
}
