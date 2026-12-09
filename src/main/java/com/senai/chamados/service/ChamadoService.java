package com.senai.chamados.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.senai.chamados.dto.CategoriaResumoResponse;
import com.senai.chamados.dto.ChamadoAtualizacaoRequest;
import com.senai.chamados.dto.ChamadoRequest;
import com.senai.chamados.dto.ChamadoResponse;
import com.senai.chamados.entity.Categoria;
import com.senai.chamados.entity.Chamado;
import com.senai.chamados.entity.StatusChamado;
import com.senai.chamados.exception.RecursoNaoEncontradoException;
import com.senai.chamados.repository.CategoriaRepository;
import com.senai.chamados.repository.ChamadoRepository;

@Service
public class ChamadoService {

    private final ChamadoRepository chamadoRepository;
    private final CategoriaRepository categoriaRepository;

    // Injecao de dependencia pelo construtor: o Spring entrega os repositories prontos
    public ChamadoService(ChamadoRepository chamadoRepository, CategoriaRepository categoriaRepository) {
        this.chamadoRepository = chamadoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional
    public ChamadoResponse cadastrar(ChamadoRequest request) {
        // Regra: a categoria informada precisa existir (senao 404)
        Categoria categoria = buscarCategoria(request.categoriaId());

        Chamado chamado = new Chamado();
        chamado.setTitulo(request.titulo());
        chamado.setDescricao(request.descricao());
        chamado.setLocal(request.local());
        chamado.setPrioridade(request.prioridade());
        chamado.setCategoria(categoria);

        // Regra: todo chamado novo comeca ABERTO e com a data/hora atual, definidos pela aplicacao
        chamado.setStatus(StatusChamado.ABERTO);
        chamado.setDataAbertura(LocalDateTime.now());

        Chamado salvo = chamadoRepository.save(chamado);
        return paraResponse(salvo);
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponse> listar() {
        return chamadoRepository.findAllByOrderByIdAsc()
                .stream()
                .map(this::paraResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ChamadoResponse buscarPorId(Long id) {
        return paraResponse(buscarChamado(id));
    }

    @Transactional
    public ChamadoResponse atualizar(Long id, ChamadoAtualizacaoRequest request) {
        // Regra: o chamado e a categoria precisam existir (senao 404)
        Chamado chamado = buscarChamado(id);
        Categoria categoria = buscarCategoria(request.categoriaId());

        // id e dataAbertura nao sao alterados; o resto vem da requisicao
        chamado.setTitulo(request.titulo());
        chamado.setDescricao(request.descricao());
        chamado.setLocal(request.local());
        chamado.setPrioridade(request.prioridade());
        chamado.setStatus(request.status());
        chamado.setCategoria(categoria);

        // A entidade ja esta sendo gerenciada pelo JPA, mas o save deixa a intencao explicita
        Chamado atualizado = chamadoRepository.save(chamado);
        return paraResponse(atualizado);
    }

    @Transactional
    public void excluir(Long id) {
        // Regra: so exclui se existir (senao 404)
        Chamado chamado = buscarChamado(id);
        chamadoRepository.delete(chamado);
    }

    private Chamado buscarChamado(Long id) {
        return chamadoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Chamado com id " + id + " não encontrado"));
    }

    private Categoria buscarCategoria(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria com id " + id + " não encontrada"));
    }

    // Converte a entidade em DTO para nunca expor a entidade JPA diretamente na API
    private ChamadoResponse paraResponse(Chamado chamado) {
        Categoria categoria = chamado.getCategoria();
        CategoriaResumoResponse categoriaResumo = new CategoriaResumoResponse(categoria.getId(), categoria.getNome());

        return new ChamadoResponse(
                chamado.getId(),
                chamado.getTitulo(),
                chamado.getDescricao(),
                chamado.getLocal(),
                chamado.getPrioridade(),
                chamado.getStatus(),
                chamado.getDataAbertura(),
                categoriaResumo);
    }
}
