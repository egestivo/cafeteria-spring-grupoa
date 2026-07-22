package ec.grupoa.core.springcafeteria.dto.product;

public class ProductResponse {

    private Long id;
    private String nombre;
    private Double precio;
    private Integer stock;
    private Boolean estado;
    private Long proveedorId;
    private String proveedorNombreEmpresa;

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

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) {
        this.precio = precio;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }

    public Long getProveedorId() {
        return proveedorId;
    }

    public void setProveedorId(Long proveedorId) {
        this.proveedorId = proveedorId;
    }

    public String getProveedorNombreEmpresa() {
        return proveedorNombreEmpresa;
    }

    public void setProveedorNombreEmpresa(String proveedorNombreEmpresa) {
        this.proveedorNombreEmpresa = proveedorNombreEmpresa;
    }

}
