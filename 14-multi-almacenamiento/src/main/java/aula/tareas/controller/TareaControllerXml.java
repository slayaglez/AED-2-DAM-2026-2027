package aula.tareas.controller;

import aula.tareas.service.ITareaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/xml/tareas")
@Tag(name = "XML", description = "Operaciones de tareas con almacenamiento XML")
public class TareaControllerXml extends AbstractTareaController implements ITareaController{

    public TareaControllerXml(@Qualifier("tareaServiceXml") ITareaService servicio) {
        super(servicio);
    }
}
