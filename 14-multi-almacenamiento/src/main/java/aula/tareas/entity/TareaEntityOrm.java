package aula.tareas.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tareas_orm")
public class TareaEntityOrm {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTarea;

    @Column(name = "titulo", nullable = false, length = 100)
    private String nombreTarea;

    public TareaEntityOrm() {}

    public TareaEntityOrm(Long idTarea, String nombreTarea) {
        this.idTarea = idTarea;
        this.nombreTarea = nombreTarea;
    }

    public Long getIdTarea() {
        return idTarea;
    }

    public String getNombreTarea() {
        return nombreTarea;
    }

}
