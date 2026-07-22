package ec.grupoa.core.springcafeteria.dto;

import java.time.LocalDate;

public class EmpleadoResponse {
    private Long id;
    private String nombre;
    private String username;
    private String email;
    private String rol;
    private LocalDate fechaIngreso;
    private Boolean estado;

    public EmpleadoResponse() {
    }

    public EmpleadoResponse(Long id, String nombre, String username, String email, String rol, LocalDate fechaIngreso, Boolean estado) {
        this.id = id;
        this.nombre = nombre;
        this.username = username;
        this.email = email;
        this.rol = rol;
        this.fechaIngreso = fechaIngreso;
        this.estado = estado;
    }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol;}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id;}

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getFechaIngreso() { return fechaIngreso;}
    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }

    public Boolean getEstado() { return estado; }
    public void setEstado(Boolean estado) { this.estado = estado; }
}
