package ec.grupoa.core.springcafeteria.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "cliente")
@PrimaryKeyJoinColumn(name = "id_persona")
public class Cliente extends Persona {

    @Column(name = "puntos_fidelidad")
    private Integer puntosFidelidad = 0;

    public Cliente() {
        super();
    }

    // Getter y Setter
    public Integer getPuntosFidelidad() {
        return puntosFidelidad;
    }

    public void setPuntosFidelidad(Integer puntosFidelidad) {
        this.puntosFidelidad = puntosFidelidad;
    }
}