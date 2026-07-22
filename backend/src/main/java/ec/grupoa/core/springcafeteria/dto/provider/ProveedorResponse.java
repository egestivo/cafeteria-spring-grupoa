package ec.grupoa.core.springcafeteria.dto.provider;

public class ProveedorResponse {

	private Long id;
	private String nombreEmpresa;
	private String contacto;
	private Boolean estado;
	private String tipo_insumo;
	private Integer totalProductos;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNombreEmpresa() {
		return nombreEmpresa;
	}

	public void setNombreEmpresa(String nombreEmpresa) {
		this.nombreEmpresa = nombreEmpresa;
	}

	public String getContacto() {
		return contacto;
	}

	public void setContacto(String contacto) {
		this.contacto = contacto;
	}

	public Boolean getEstado() {
		return estado;
	}

	public void setEstado(Boolean estado) {
		this.estado = estado;
	}

	public String getTipoInsumo() {
		return tipo_insumo;
	}

	public void setTipoInsumo(String tipo_insumo) {
		this.tipo_insumo = tipo_insumo;
	}

	public Integer getTotalProductos() {
		return totalProductos;
	}

	public void setTotalProductos(Integer totalProductos) {
		this.totalProductos = totalProductos;
	}
}
