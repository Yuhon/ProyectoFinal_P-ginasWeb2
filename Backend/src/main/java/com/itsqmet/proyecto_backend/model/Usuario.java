package com.itsqmet.proyecto_backend.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.util.List;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El campo nombre no puede estar vacio")
    private String nombre;

    @NotBlank(message = "El campo email no puede estar vacio")
    @Email(message = "El correo no tiene el formáto válido")
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank(message = "El campo contraseña no puede estar vacio")
    @Size(min = 8, message = "La contraseña debe tener más de 8 caracteres")
    private String contrasenia;

    @NotBlank(message = "El campo rol no puede estar vacio")
    @Column(nullable = false)
    private String rol;

    @NotNull(message = "El campo saldo no puede estar vacio")
    @Min(value = 0, message = "El saldo no puede ser negativo")
    private Double saldo;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL)
    @JsonManagedReference("usuario-movimiento")
    private List<Movimiento> movimiento;

    /// ///////////////

    public Usuario() {
    }

    public Usuario(String nombre, String email, String contrasenia, String rol, Double saldo, List<Movimiento> movimiento) {
        this.nombre = nombre;
        this.email = email;
        this.contrasenia = contrasenia;
        this.rol = rol;
        this.saldo = saldo;
        this.movimiento = movimiento;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getContrasenia() {
        return contrasenia;
    }

    public void setContrasenia(String contrasenia) {
        this.contrasenia = contrasenia;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public Double getSaldo() {
        return saldo;
    }

    public void setSaldo(Double saldo) {
        this.saldo = saldo;
    }

    public List<Movimiento> getMovimiento() { return movimiento; }

    public void setMovimiento(List<Movimiento> movimiento) { this.movimiento = movimiento; }
}
