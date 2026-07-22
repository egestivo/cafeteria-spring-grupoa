package ec.grupoa.core.springcafeteria.domain;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "empleado")
@PrimaryKeyJoinColumn(name = "id_persona")
public class Empleado extends Persona{

    @Column(nullable = false, length = 100)
    private String rol;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    private LocalDate fechaIngreso;


    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }
}
