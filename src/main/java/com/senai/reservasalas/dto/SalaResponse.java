package com.senai.reservasalas.dto;

import com.senai.reservasalas.entity.Sala;

public record SalaResponse(
        Long id,
        String nome,
        String localizacao,
        Integer capacidade,
        Boolean ativa
) {
    public static SalaResponse from(Sala sala) {
        return new SalaResponse(sala.getId(), sala.getNome(), sala.getLocalizacao(),
                sala.getCapacidade(), sala.getAtiva());
    }
}
