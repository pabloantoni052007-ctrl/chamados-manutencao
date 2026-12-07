package com.senai.reservasalas.controller;

import com.senai.reservasalas.dto.ReservaCancelamentoResponse;
import com.senai.reservasalas.dto.ReservaListaResponse;
import com.senai.reservasalas.dto.ReservaRequest;
import com.senai.reservasalas.dto.ReservaResponse;
import com.senai.reservasalas.entity.StatusReserva;
import com.senai.reservasalas.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @PostMapping
    public ResponseEntity<ReservaResponse> criar(@RequestBody @Valid ReservaRequest request) {
        ReservaResponse criada = reservaService.criar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criada.id())
                .toUri();
        return ResponseEntity.created(location).body(criada);
    }

    @GetMapping
    public List<ReservaListaResponse> listar(@RequestParam(required = false) Long salaId,
                                             @RequestParam(required = false) StatusReserva status) {
        return reservaService.listar(salaId, status);
    }

    @GetMapping("/{id}")
    public ReservaResponse buscarPorId(@PathVariable Long id) {
        return reservaService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public ReservaResponse atualizar(@PathVariable Long id, @RequestBody @Valid ReservaRequest request) {
        return reservaService.atualizar(id, request);
    }

    // PATCH: alteração parcial do recurso (apenas o status muda para CANCELADA)
    @PatchMapping("/{id}/cancelamento")
    public ReservaCancelamentoResponse cancelar(@PathVariable Long id) {
        return reservaService.cancelar(id);
    }
}
