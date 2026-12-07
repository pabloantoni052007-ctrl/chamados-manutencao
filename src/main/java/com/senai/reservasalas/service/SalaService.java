package com.senai.reservasalas.service;

import com.senai.reservasalas.dto.SalaRequest;
import com.senai.reservasalas.dto.SalaResponse;
import com.senai.reservasalas.entity.Sala;
import com.senai.reservasalas.exception.RecursoNaoEncontradoException;
import com.senai.reservasalas.repository.SalaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SalaService {

    private final SalaRepository salaRepository;

    public SalaService(SalaRepository salaRepository) {
        this.salaRepository = salaRepository;
    }

    @Transactional
    public SalaResponse criar(SalaRequest request) {
        boolean ativa = request.ativa() == null || request.ativa();
        Sala sala = new Sala(request.nome().trim(), request.localizacao().trim(), request.capacidade(), ativa);
        return SalaResponse.from(salaRepository.save(sala));
    }

    @Transactional(readOnly = true)
    public List<SalaResponse> listar() {
        return salaRepository.findAll().stream()
                .map(SalaResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public SalaResponse buscarPorId(Long id) {
        return SalaResponse.from(buscarEntidade(id));
    }

    /** Usado também pelo ReservaService para obter a sala persistida. */
    @Transactional(readOnly = true)
    public Sala buscarEntidade(Long id) {
        return salaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Sala não encontrada: id " + id));
    }
}
