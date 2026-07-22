package ec.grupoa.core.springcafeteria.dto.provider;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ProveedorUpdateRequest {

	@NotBlank(message = "El nombre de la empresa no puede estar vacío")
	@Size(min = 3, max = 150, message = "El nombre de la empresa debe tener entre 3 y 150 caracteres")
	private String nombreEmpresa;

	@NotBlank(message = "El contacto no puede estar vacío")
	@Pattern(regexp = "^0\\d{9}$", message = "El contacto debe empezar con 0 y tener exactamente 10 dígitos")
	private String contacto;

	@NotBlank(message = "El tipo de insumo no puede estar vacío")
	@Size(min = 3, max = 100, message = "El tipo de insumo debe tener entre 3 y 100 caracteres")
	@JsonProperty("tipo_insumo")
	private String tipoInsumo;

	private Boolean estado;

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

	public String getTipoInsumo() {
		return tipoInsumo;
	}

	public void setTipoInsumo(String tipoInsumo) {
		this.tipoInsumo = tipoInsumo;
	}

	public Boolean getEstado() {
		return estado;
	}

	public void setEstado(Boolean estado) {
		this.estado = estado;
	}
}
