package ec.grupoa.core.springcafeteria.dto.auth;

public class LoginResponse {
    private String token;
    private Long id;
    private String nombre;
    private String username;
    private String rol;
    private Boolean estado;

    public LoginResponse() {
    }

    public LoginResponse(String token, Long id, String nombre, String username, String rol, Boolean estado) {
        this.token = token;
        this.id = id;
        this.nombre = nombre;
        this.username = username;
        this.rol = rol;
        this.estado = estado;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }
}
