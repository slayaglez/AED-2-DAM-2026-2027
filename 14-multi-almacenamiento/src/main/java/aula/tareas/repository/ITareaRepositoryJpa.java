package aula.tareas.repository;

import aula.tareas.entity.TareaEntityOrm;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio JPA de tareas sobre la tabla tareas_orm.
 * Hereda de JpaRepository las operaciones CRUD:
 * findAll devuelve la lista de tareas, findById recibe un id y devuelve
 * un Optional vacio si no existe, save recibe la entidad y la devuelve con ID,
 * existsById indica si existe el id (true / false) y deleteById elimina por id.
 */
public interface ITareaRepositoryJpa extends JpaRepository<TareaEntityOrm, Long> {
}
