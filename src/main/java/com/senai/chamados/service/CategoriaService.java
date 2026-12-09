package com.senai.chamados.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.senai.chamados.dto.CategoriaRequest;
import com.senai.chamados.dto.CategoriaResponse;
import com.senai.chamados.entity.Categoria;
import com.senai.chamados.repository.CategoriaRepository;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    // Injecao de dependencia pelo construtor: o Spring entrega o repository pronto
    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional
    public CategoriaResponse cadastrar(CategoriaRequest request) {
        Categoria categoria = new Categoria();
        categoria.setNome(request.nome());
        categoria.setDescricao(request.descricao());

        Categoria salva = categoriaRepository.save(categoria);
        return paraResponse(salva);
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAllByOrderByIdAsc()
                .stream()
                .map(this::paraResponse)
                .toList();
    }

    // Converte a entidade em DTO para nunca expor a entidade JPA diretamente na API
    private CategoriaResponse paraResponse(Categoria categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNome(), categoria.getDescricao());
    }
}
