package aula.tareas.repository;

import aula.tareas.entity.TareaEntityJdbc;
import aula.tareas.mapper.TareaMapperJdbc;
import aula.tareas.modelo.Tarea;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Qualifier("tareaRepositoryJdbc")
public class TareaRepositoryJdbc implements ITareaRepository {

    private final JdbcTemplate jdbc;

    public TareaRepositoryJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Tarea> findAll() {
        String query = "SELECT id, titulo FROM tareas_jdbc ORDER BY id";
        return jdbc.query(query, TareaMapperJdbc::mapRow).stream().map(TareaMapperJdbc::toDomain).toList();
    }

    @Override
    public Optional<Tarea> findById(long id) {
        String query = "SELECT id, titulo FROM tareas_jdbc WHERE id = ?";
        return jdbc.query(query, TareaMapperJdbc::mapRow, id).stream().findFirst().map(TareaMapperJdbc::toDomain);
    }

    @Override
    public Tarea create(Tarea tarea) {
        String query = "INSERT INTO tareas_jdbc (titulo) VALUES (?) RETURNING id";
        TareaEntityJdbc fila = TareaMapperJdbc.toEntity(tarea);
        Long id = jdbc.queryForObject(query, Long.class, fila.nombreTarea());
        return new Tarea(id, fila.nombreTarea());
    }

    @Override
    public Optional<Tarea> update(Tarea tarea) {
        String query = "UPDATE tareas_jdbc SET titulo = ? WHERE id = ?";
        TareaEntityJdbc fila = TareaMapperJdbc.toEntity(tarea);
        int filas = jdbc.update(query, fila.nombreTarea(), fila.idTarea());
        return filas == 1 ? Optional.of(tarea) : Optional.empty();
    }

    @Override
    public boolean delete(long id) {
        String query = "DELETE FROM tareas_jdbc WHERE id = ?";
        return jdbc.update(query, id) == 1;
    }
}
