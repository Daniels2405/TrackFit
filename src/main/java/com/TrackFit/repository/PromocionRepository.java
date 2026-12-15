package com.TrackFit.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.TrackFit.domain.Promocion;

/**
 * Repositorio para la entidad Promocion.
 */
@Repository
public interface PromocionRepository extends JpaRepository<Promocion, Integer> {

    List<Promocion> findAllByOrderByIdPromocionDesc();

    @Query("SELECT p FROM Promocion p WHERE p.activo = true "
            + "AND (p.fechaInicio IS NULL OR p.fechaInicio <= :hoy) "
            + "AND (p.fechaFin IS NULL OR p.fechaFin >= :hoy) "
            + "ORDER BY p.idPromocion DESC")
    List<Promocion> findVigentes(@Param("hoy") LocalDate hoy);
}
