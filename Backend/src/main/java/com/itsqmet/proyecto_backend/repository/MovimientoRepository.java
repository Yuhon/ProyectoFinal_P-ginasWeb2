package com.itsqmet.proyecto_backend.repository;

import com.itsqmet.proyecto_backend.model.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimientoRepository extends JpaRepository <Movimiento, Long> {

    List<Movimiento> findByUsuarioId(Long idUsuario);

    List<Movimiento> findByTipo(String tipo);

    List<Movimiento> findByUsuarioIdAndTipo(Long idUsuario, String tipo);
}
