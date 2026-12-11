package models;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.sql.Date;


@Getter
@Setter
@Entity
@Table(name = "mascota")
@NoArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Mascota implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private int id;
    @Column (name = "nombre" , nullable = false , length = 50)
    private String nombre;
    @Column (name = "especie" , nullable = false , length = 30)
    private String especie;
    @Column (name = "fecha_nacimiento")
    private Date fecha_nacimiento;
    @Column (name = "nombre_dueno", nullable = false,length = 80)
    private String nombre_dueno;
    @Column (name = "telefono_dueno",length = 20)
    private String telefono_dueno;
    @Column (name = "ultima_visita")
    private Date ultima_visita;



}
