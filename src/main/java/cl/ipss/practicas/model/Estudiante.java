package cl.ipss.practicas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Perfil de estudiante egresado que registra y consulta sus prácticas profesionales.
 */
@Getter
@Setter
@Entity
@Table(name = "estudiantes")
@PrimaryKeyJoinColumn(name = "id")
public class Estudiante extends Persona {

    @Column(nullable = false, length = 100)
    private String carrera;

    @Column(name = "anio_egreso", nullable = false)
    private Integer anioEgreso;

    @Column(nullable = false, length = 20)
    private String seccion;
}
