package com.itsqmet.proyecto_backend.controller;

import com.itsqmet.proyecto_backend.model.Movimiento;
import com.itsqmet.proyecto_backend.model.Usuario;
import com.itsqmet.proyecto_backend.repository.UsuarioRepository;
import com.itsqmet.proyecto_backend.service.MovimientoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/movimientos")
@CrossOrigin("*")
public class MovimientoController {

    @Autowired
    private MovimientoService movimientoService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // El Cliente autenticado solo puede operar sobre sus propios movimientos; el Admin puede sobre todos.
    private boolean esAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private boolean esElMismoUsuario(Long idUsuario) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Usuario usuario = usuarioRepository.findById(idUsuario).orElse(null);
        return usuario != null && usuario.getNombre().equals(auth.getName());
    }

    @GetMapping
    public ResponseEntity<?> obtenerTodos() {
        if (!esAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Solo el administrador puede ver todos los movimientos"));
        }
        List<Movimiento> movimientos = movimientoService.obtenerTodo();
        return ResponseEntity.ok(movimientos);
    }

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<?> obtenerPorUsuario(@PathVariable Long idUsuario) {
        if (!esAdmin() && !esElMismoUsuario(idUsuario)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "No puedes ver los movimientos de otro usuario"));
        }
        List<Movimiento> movimientos = movimientoService.obtenerPorUsuario(idUsuario);
        if (movimientos.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "No se encontraron movimientos para el usuario con id " + idUsuario));
        }
        return ResponseEntity.ok(movimientos);
    }

    @PostMapping("/usuario/{idUsuario}")
    public ResponseEntity<?> crearMovimiento(
            @PathVariable Long idUsuario,
            @Valid @RequestBody Movimiento movimiento,
            BindingResult result) {

        if (!esAdmin() && !esElMismoUsuario(idUsuario)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "No puedes registrar movimientos de otro usuario"));
        }

        if (result.hasErrors()) {
            Map<String, String> errores = new HashMap<>();
            result.getFieldErrors().forEach(error ->
                    errores.put(error.getField(), error.getDefaultMessage())
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errores);
        }

        try {
            Movimiento nuevo = movimientoService.crearMovimiento(idUsuario, movimiento);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("mensaje", "Movimiento registrado correctamente", "movimiento", nuevo));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // La cuenta de origen SIEMPRE es la del usuario autenticado (no se puede pasar por parámetro,
    // para que un cliente no pueda transferir dinero desde una cuenta que no es la suya).
    // El destino se puede indicar por id o por nombre de usuario.
    public static class TransferenciaRequest {
        public String destino;
        public Double monto;
    }

    @PostMapping("/transferir")
    public ResponseEntity<?> transferir(@RequestBody TransferenciaRequest request) {

        if (request.destino == null || request.destino.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Debes indicar el usuario destino"));
        }
        if (request.monto == null || request.monto <= 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "El monto debe ser mayor a 0"));
        }

        String nombreOrigen = SecurityContextHolder.getContext().getAuthentication().getName();
        Usuario origen = usuarioRepository.findByNombre(nombreOrigen).orElseThrow();

        Usuario destino;
        try {
            Long idDestino = Long.parseLong(request.destino.trim());
            destino = usuarioRepository.findById(idDestino).orElse(null);
        } catch (NumberFormatException e) {
            destino = usuarioRepository.findByNombre(request.destino.trim()).orElse(null);
        }

        if (destino == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "No se encontró el usuario destino: " + request.destino));
        }
        if (destino.getId().equals(origen.getId())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "No puedes transferirte dinero a ti mismo"));
        }

        try {
            movimientoService.transferir(origen.getId(), destino.getId(), request.monto);
            return ResponseEntity.ok(Map.of(
                    "mensaje", "Transferencia de $" + request.monto + " a " + destino.getNombre() + " realizada con éxito"
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        if (!esAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Solo el administrador puede eliminar movimientos"));
        }
        if (movimientoService.eliminar(id)) {
            return ResponseEntity.ok(Map.of("mensaje", "Movimiento eliminado correctamente"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Movimiento con id " + id + " no encontrado"));
    }
}

