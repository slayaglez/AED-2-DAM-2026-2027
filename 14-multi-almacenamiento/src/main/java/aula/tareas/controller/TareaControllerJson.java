package aula.tareas.controller;

import aula.tareas.service.ITareaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/json/tareas")
@Tag(name = "JSON", description = "Operaciones de tareas con almacenamiento JSON")
public class TareaControllerJson extends AbstractTareaController implements ITareaController{

    public TareaControllerJson(@Qualifier("tareaServiceJson") ITareaService servicio) {
        super(servicio);
    }
}
