package aula.tareas.controller;

import aula.tareas.service.ITareaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orm/tareas")
@Tag(name = "ORM", description = "Operaciones de tareas con almacenamiento ORM")
public class TareaControllerOrm extends AbstractTareaController implements ITareaController{

    public TareaControllerOrm(@Qualifier("tareaServiceOrm") ITareaService servicio) {
        super(servicio);
    }
}
