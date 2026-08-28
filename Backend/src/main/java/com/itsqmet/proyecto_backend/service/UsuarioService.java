package com.itsqmet.proyecto_backend.service;

import com.itsqmet.proyecto_backend.model.Usuario;
import com.itsqmet.proyecto_backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> obtenerPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    public Optional<String> registrar(Usuario usuario) {

        if (usuarioRepository.existsByNombre(usuario.getNombre())) {
            return Optional.of("El usuario ya está en uso");
        }

        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            return Optional.of("El email ya está registrado");
        }

        String contrasenaHasheada = passwordEncoder.encode(usuario.getContrasenia());
        usuario.setContrasenia(contrasenaHasheada);

        usuarioRepository.save(usuario);
        return Optional.empty();
    }

    public boolean eliminar(Long id) {
        if (usuarioRepository.existsById(id)) {
            usuarioRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public Optional<Usuario> actualizar(Long id, Usuario usuarioActualizado) {
        return usuarioRepository.findById(id).map(usuario -> {
            usuario.setNombre(usuarioActualizado.getNombre());

            String contrasenaHasheada = passwordEncoder.encode(usuarioActualizado.getContrasenia());
            usuario.setContrasenia(contrasenaHasheada);

            usuario.setEmail(usuarioActualizado.getEmail());
            usuario.setRol(usuarioActualizado.getRol());
            usuario.setSaldo(usuarioActualizado.getSaldo());
            usuario.setMovimiento(usuarioActualizado.getMovimiento());
            return usuarioRepository.save(usuario);
        });
    }

    public Optional<Usuario> buscarPorUsuario(String usuario) {
        return usuarioRepository.findByNombre(usuario);
    }

    public List<Usuario> buscarPorRol(String rol) {
        return usuarioRepository.findByRol(rol);
    }

}