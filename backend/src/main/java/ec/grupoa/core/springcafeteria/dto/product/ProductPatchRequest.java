package ec.grupoa.core.springcafeteria.dto.product;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public class ProductPatchRequest {
	private String nombre;

	@PositiveOrZero(message = "El precio del producto no puede ser negativo")
	private Double precio;

	@PositiveOrZero(message = "El stock del producto no puede ser negativo")
	private Integer stock;

	private Boolean estado;

	@Positive(message = "El id del proveedor debe ser mayor que cero")
	private Long proveedorId;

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
}
