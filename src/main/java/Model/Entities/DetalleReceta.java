package Model.Entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "detalle_receta")
public class DetalleReceta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle")
    private Long idDetalle;

    @Column(name = "id_plato")
    private Long idPlato;

    @ManyToOne
    @JoinColumn(name = "id_plato", insertable = false, updatable = false)
    private Plato plato;

    @Column(name = "id_insumo")
    private Long idInsumo;

    @ManyToOne
    @JoinColumn(name = "id_insumo", insertable = false, updatable = false)
    private Insumo insumo;

    @Column(name = "cantidad")
    private Double cantidad;

    public DetalleReceta() {
    }

    public DetalleReceta(Long idPlato, Long idInsumo, Double cantidad) {
        this.idPlato = idPlato;
        this.idInsumo = idInsumo;
        this.cantidad = cantidad;
    }

    public DetalleReceta(Long idDetalle, Long idPlato, Long idInsumo, Double cantidad) {
        this.idDetalle = idDetalle;
        this.idPlato = idPlato;
        this.idInsumo = idInsumo;
        this.cantidad = cantidad;
    }

    public Long getIdDetalle() {
        return idDetalle;
    }

    public void setIdDetalle(Long idDetalle) {
        this.idDetalle = idDetalle;
    }

    public Long getIdPlato() {
        return idPlato;
    }

    public void setIdPlato(Long idPlato) {
        this.idPlato = idPlato;
    }

    public Long getIdInsumo() {
        return idInsumo;
    }

    public void setIdInsumo(Long idInsumo) {
        this.idInsumo = idInsumo;
    }

    public Double getCantidad() {
        return cantidad;
    }

    public void setCantidad(Double cantidad) {
        this.cantidad = cantidad;
    }

    public Plato getPlato() {
        return plato;
    }

    public void setPlato(Plato plato) {
        this.plato = plato;
    }

    public Insumo getInsumo() {
        return insumo;
    }

    public void setInsumo(Insumo insumo) {
        this.insumo = insumo;
    }
}
