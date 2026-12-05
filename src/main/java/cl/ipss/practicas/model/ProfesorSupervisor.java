package cl.ipss.practicas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Perfil de profesor supervisor habilitado para administrar todas las prácticas y catálogos.
 */
@Getter
@Setter
@Entity
@Table(name = "profesores_supervisores")
@PrimaryKeyJoinColumn(name = "id")
public class ProfesorSupervisor extends Persona {

    @Column(nullable = false, length = 80)
    private String departamento;

    @Column(nullable = false, length = 100)
    private String especialidad;

    @Column(name = "titulo_profesional", nullable = false, length = 120)
    private String tituloProfesional;
}
