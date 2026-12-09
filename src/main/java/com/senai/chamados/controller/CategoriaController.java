package com.senai.chamados.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.senai.chamados.dto.CategoriaRequest;
import com.senai.chamados.dto.CategoriaResponse;
import com.senai.chamados.service.CategoriaService;

import jakarta.validation.Valid;

// Controller so cuida do HTTP (rotas, status, corpo); as regras ficam no service
@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    // @Valid dispara as validacoes do DTO; se falhar, o GlobalExceptionHandler devolve 400
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse cadastrar(@Valid @RequestBody CategoriaRequest request) {
        return categoriaService.cadastrar(request);
    }

    @GetMapping
    public List<CategoriaResponse> listar() {
        return categoriaService.listar();
    }
}
