package com.senai.reservasalas.repository;

import com.senai.reservasalas.entity.Reserva;
import com.senai.reservasalas.entity.StatusReserva;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    /**
     * Existe reserva AGENDADA na mesma sala cujo período se sobrepõe a [inicio, fim)?
     * Períodos que apenas "encostam" (fim de uma = início da outra) não conflitam.
     */
    @Query("""
            SELECT COUNT(r) > 0 FROM Reserva r
            WHERE r.sala.id = :salaId
              AND r.status = com.senai.reservasalas.entity.StatusReserva.AGENDADA
              AND r.dataHoraInicio < :fim
              AND r.dataHoraFim > :inicio
            """)
    boolean existsConflito(@Param("salaId") Long salaId,
                           @Param("inicio") LocalDateTime inicio,
                           @Param("fim") LocalDateTime fim);

    /** Igual a {@link #existsConflito}, mas desconsidera a própria reserva (usado na atualização). */
    @Query("""
            SELECT COUNT(r) > 0 FROM Reserva r
            WHERE r.sala.id = :salaId
              AND r.status = com.senai.reservasalas.entity.StatusReserva.AGENDADA
              AND r.dataHoraInicio < :fim
              AND r.dataHoraFim > :inicio
              AND r.id <> :reservaId
            """)
    boolean existsConflitoIgnorando(@Param("salaId") Long salaId,
                                    @Param("inicio") LocalDateTime inicio,
                                    @Param("fim") LocalDateTime fim,
                                    @Param("reservaId") Long reservaId);

    @Override
    @EntityGraph(attributePaths = "sala")
    Optional<Reserva> findById(Long id);

    @Override
    @EntityGraph(attributePaths = "sala")
    List<Reserva> findAll(Sort sort);

    @EntityGraph(attributePaths = "sala")
    List<Reserva> findBySalaId(Long salaId, Sort sort);

    @EntityGraph(attributePaths = "sala")
    List<Reserva> findByStatus(StatusReserva status, Sort sort);

    @EntityGraph(attributePaths = "sala")
    List<Reserva> findBySalaIdAndStatus(Long salaId, StatusReserva status, Sort sort);
}
