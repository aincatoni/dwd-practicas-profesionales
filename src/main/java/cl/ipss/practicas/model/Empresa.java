package cl.ipss.practicas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Empresa receptora donde los estudiantes desarrollan su práctica profesional.
 */
@Getter
@Setter
@Entity
@Table(name = "empresas")
public class Empresa extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rut_empresa", nullable = false, unique = true, length = 15)
    private String rutEmpresa;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, length = 80)
    private String rubro;

    @Column(nullable = false, length = 180)
    private String direccion;

    @Column(nullable = false, length = 25)
    private String telefono;

    @Column(name = "email_contacto", nullable = false, length = 120)
    private String emailContacto;
}
