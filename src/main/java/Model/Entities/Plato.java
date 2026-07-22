package Model.Entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "plato")
public class Plato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plato")
    private Long idPlato;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "id_marca")
    private Long idMarca;

    @ManyToOne
    @JoinColumn(name = "id_marca", insertable = false, updatable = false)
    private Marca marca;

    @Transient
    private List<DetalleReceta> receta = new ArrayList<>();

    public Plato() {
    }

    public Plato(String nombre, Long idMarca) {
        this.nombre = nombre;
        this.idMarca = idMarca;
    }

    public Plato(Long idPlato, String nombre, Long idMarca) {
        this.idPlato = idPlato;
        this.nombre = nombre;
        this.idMarca = idMarca;
    }

    public Long getIdPlato() {
        return idPlato;
    }

    public void setIdPlato(Long idPlato) {
        this.idPlato = idPlato;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Long getIdMarca() {
        return idMarca;
    }

    public void setIdMarca(Long idMarca) {
        this.idMarca = idMarca;
    }

    public List<DetalleReceta> getReceta() {
        return receta;
    }

    public void setReceta(List<DetalleReceta> receta) {
        this.receta = receta;
    }

    public Marca getMarca() {
        return marca;
    }

    public void setMarca(Marca marca) {
        this.marca = marca;
    }
}
