package aula.tareas.mapper;

import aula.tareas.entity.TareaEntityJdbc;
import aula.tareas.modelo.Tarea;

import java.sql.ResultSet;
import java.sql.SQLException;

public final class TareaMapperJdbc {
    private TareaMapperJdbc() {}

    public static TareaEntityJdbc toEntity(Tarea tarea) {
        return new TareaEntityJdbc(tarea.identificador(), tarea.nombre());
    }

    public static Tarea toDomain(TareaEntityJdbc entity) {
        return new Tarea(entity.idTarea(), entity.nombreTarea());
    }

    public static TareaEntityJdbc mapRow(ResultSet rs, int fila) throws SQLException {
        return new TareaEntityJdbc(rs.getLong("id"), rs.getString("titulo"));
    }
}
