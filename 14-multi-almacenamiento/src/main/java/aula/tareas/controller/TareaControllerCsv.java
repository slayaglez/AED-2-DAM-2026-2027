package aula.tareas.controller;

import aula.tareas.service.ITareaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

@RestController("tareaControllerCsv")
@RequestMapping("/api/csv/tareas")
@Tag(name = "CSV", description = "Operaciones de tareas con almacenamiento CSV")
public class TareaControllerCsv extends AbstractTareaController implements ITareaController{

    public TareaControllerCsv(@Qualifier("tareaServiceCsv") ITareaService servicio) {
        super(servicio);
    }
}
