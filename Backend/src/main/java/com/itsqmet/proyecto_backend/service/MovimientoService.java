package com.itsqmet.proyecto_backend.service;


import com.itsqmet.proyecto_backend.model.Movimiento;
import com.itsqmet.proyecto_backend.model.Usuario;
import com.itsqmet.proyecto_backend.repository.MovimientoRepository;
import com.itsqmet.proyecto_backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class MovimientoService {

    @Autowired
    private MovimientoRepository movimientoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public List<Movimiento> obtenerTodo() {
        return movimientoRepository.findAll();
    }

    public List<Movimiento> obtenerPorUsuario(Long idUsuario) {
        return movimientoRepository.findByUsuarioId(idUsuario);
    }

    public Movimiento crearMovimiento(Long idUsuario, Movimiento movimiento) {
        Usuario usuario = usuarioRepository.findById(idUsuario).orElseThrow();

        if (movimiento.getTipo().equalsIgnoreCase("Retiro")
                && usuario.getSaldo() < movimiento.getMonto()) {
            throw new RuntimeException("Saldo insuficiente");
        }

        if (movimiento.getTipo().equalsIgnoreCase("Depósito")) {
            usuario.setSaldo(usuario.getSaldo() + movimiento.getMonto());
        } else {
            usuario.setSaldo(usuario.getSaldo() - movimiento.getMonto());
        }

        usuarioRepository.save(usuario);
        movimiento.setUsuario(usuario);
        movimiento.setFecha(LocalDate.now());
        return movimientoRepository.save(movimiento);
    }

    public boolean eliminar(Long id) {
        if (movimientoRepository.existsById(id)) {
            movimientoRepository.deleteById(id);
            return true;
        }
        return false;
    }




    //no usaremos la opcion de actualizar por motivos de logica de negocio





    public void transferir(Long idOrigen, Long idDestino, Double monto) {
        Usuario origen = usuarioRepository.findById(idOrigen).orElseThrow();
        Usuario destino = usuarioRepository.findById(idDestino).orElseThrow();

        if (origen.getSaldo() < monto) {
            throw new RuntimeException("Saldo insuficiente");
        }

        // Actualizar saldos
        origen.setSaldo(origen.getSaldo() - monto);
        destino.setSaldo(destino.getSaldo() + monto);

        usuarioRepository.save(origen);
        usuarioRepository.save(destino);

        // Registrar movimientos
        Movimiento retiro = new Movimiento();
        retiro.setTipo("Retiro");
        retiro.setMonto(monto);
        retiro.setFecha(LocalDate.now());
        retiro.setDescripcion("Transferencia a " + destino.getNombre());
        retiro.setUsuario(origen);

        Movimiento deposito = new Movimiento();
        deposito.setTipo("Depósito");
        deposito.setMonto(monto);
        deposito.setFecha(LocalDate.now());
        deposito.setDescripcion("Transferencia recibida de " + origen.getNombre());
        deposito.setUsuario(destino);

        movimientoRepository.save(retiro);
        movimientoRepository.save(deposito);
    }

}
