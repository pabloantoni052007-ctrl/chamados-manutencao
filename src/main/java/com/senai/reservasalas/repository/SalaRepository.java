package com.senai.reservasalas.repository;

import com.senai.reservasalas.entity.Sala;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SalaRepository extends JpaRepository<Sala, Long> {

    /**
     * Busca a sala bloqueando a linha (SELECT ... FOR UPDATE) até o fim da transação.
     * Serializa reservas simultâneas da mesma sala, para que duas requisições
     * concorrentes não passem ao mesmo tempo pela verificação de conflito.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Sala s WHERE s.id = :id")
    Optional<Sala> findByIdParaReserva(@Param("id") Long id);
}
