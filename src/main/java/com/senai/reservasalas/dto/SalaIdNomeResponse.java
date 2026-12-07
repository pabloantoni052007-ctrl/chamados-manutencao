package com.senai.reservasalas.dto;

import com.senai.reservasalas.entity.Sala;

/** Sala aninhada na listagem de reservas (apenas id e nome, como no enunciado). */
public record SalaIdNomeResponse(Long id, String nome) {

    public static SalaIdNomeResponse from(Sala sala) {
        return new SalaIdNomeResponse(sala.getId(), sala.getNome());
    }
}
