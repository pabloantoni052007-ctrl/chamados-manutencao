package com.senai.reservasalas.repository;

import com.senai.reservasalas.entity.Sala;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalaRepository extends JpaRepository<Sala, Long> {
}
