package com.itsqmet.proyecto_backend.repository;

import com.itsqmet.proyecto_backend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository <Usuario, Long> {

    Optional<Usuario> findByNombre(String nombre);

    List<Usuario> findByRol(String rol);

    boolean existsByNombre(String nombre);
    boolean existsByEmail(String email);
}
