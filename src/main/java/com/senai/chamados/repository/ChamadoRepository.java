package com.senai.chamados.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.senai.chamados.entity.Chamado;

public interface ChamadoRepository extends JpaRepository<Chamado, Long> {

    // O Spring Data gera a consulta a partir do nome: SELECT ... ORDER BY id ASC
    List<Chamado> findAllByOrderByIdAsc();
}
