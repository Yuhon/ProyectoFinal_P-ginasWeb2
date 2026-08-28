package com.itsqmet.proyecto_backend.config;

import com.itsqmet.proyecto_backend.model.Usuario;
import com.itsqmet.proyecto_backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository, BCryptPasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Solo se ejecuta si la tabla de usuarios está vacía, para no pisar datos existentes.
    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            Usuario admin = new Usuario();
            admin.setNombre("admin");
            admin.setEmail("admin@banco.com");
            admin.setContrasenia(passwordEncoder.encode("admin123"));
            admin.setRol("ADMIN");
            admin.setSaldo(0.0);
            usuarioRepository.save(admin);

            Usuario cliente = new Usuario();
            cliente.setNombre("cliente");
            cliente.setEmail("cliente@banco.com");
            cliente.setContrasenia(passwordEncoder.encode("cliente123"));
            cliente.setRol("CLIENTE");
            cliente.setSaldo(500.0);
            usuarioRepository.save(cliente);

            System.out.println("== Usuarios de prueba creados: admin/admin123 (ADMIN) y cliente/cliente123 (CLIENTE) ==");
        }
    }
}
