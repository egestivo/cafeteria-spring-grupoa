package ec.grupoa.core.springcafeteria.dto.provider;

import jakarta.validation.constraints.Pattern;

/**
 * DTO para actualizaciones parciales (PATCH) de Proveedor.
 * Todos los campos son opcionales; el servicio aplicará solo los no nulos.
 */
public class ProveedorPatchRequest {

    private String nombreEmpresa;

    /**
     * Contacto opcional; si se envía, debe ser exactamente 10 dígitos.
     */
    @Pattern(regexp = "\\d{10}", message = "El contacto debe contener exactamente 10 dígitos")
    private String contacto;

    private String tipo_insumo;

    /**
     * Estado opcional para soft delete / activar
     */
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
        return tipo_insumo;
    }

    public void setTipoInsumo(String tipo_insumo) {
        this.tipo_insumo = tipo_insumo;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }
}

