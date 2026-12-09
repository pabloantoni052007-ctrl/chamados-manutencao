package com.senai.chamados.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.senai.chamados.dto.ChamadoAtualizacaoRequest;
import com.senai.chamados.dto.ChamadoRequest;
import com.senai.chamados.dto.ChamadoResponse;
import com.senai.chamados.service.ChamadoService;

import jakarta.validation.Valid;

// Controller so cuida do HTTP (rotas, status, corpo); as regras ficam no service
@RestController
@RequestMapping("/chamados")
public class ChamadoController {

    private final ChamadoService chamadoService;

    public ChamadoController(ChamadoService chamadoService) {
        this.chamadoService = chamadoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChamadoResponse cadastrar(@Valid @RequestBody ChamadoRequest request) {
        return chamadoService.cadastrar(request);
    }

    @GetMapping
    public List<ChamadoResponse> listar() {
        return chamadoService.listar();
    }

    @GetMapping("/{id}")
    public ChamadoResponse buscarPorId(@PathVariable Long id) {
        return chamadoService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public ChamadoResponse atualizar(@PathVariable Long id, @Valid @RequestBody ChamadoAtualizacaoRequest request) {
        return chamadoService.atualizar(id, request);
    }

    // 204: exclusao feita com sucesso, sem corpo na resposta
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        chamadoService.excluir(id);
    }
}
