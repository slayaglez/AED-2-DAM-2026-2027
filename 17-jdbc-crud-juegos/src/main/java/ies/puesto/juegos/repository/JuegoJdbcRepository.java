package ies.puesto.juegos.repository;

import ies.puesto.juegos.entity.JuegoEntity;
import ies.puesto.juegos.mapper.JuegoEntityMapper;
import ies.puesto.juegos.mapper.JuegoRowMapper;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class JuegoJdbcRepository implements IJuegoRepository {

    private static final String COLUMNAS =
            "SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos "
                    + "FROM juegos ";

    private final JdbcTemplate jdbcTemplate;
    private final JuegoRowMapper rowMapper = new JuegoRowMapper();

    public JuegoJdbcRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Juego> listar() {
        String sql = COLUMNAS + "ORDER BY id";
        return aDominio(jdbcTemplate.query(sql, rowMapper));
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        String sql = COLUMNAS + "WHERE id = ?";
        return primero(jdbcTemplate.query(sql, rowMapper, id));
    }

    @Override
    public long crear(DatosJuego datos) {
        // RETURNING id devuelve el ID que SQLite ha generado para la nueva fila
        String sql = "INSERT INTO juegos "
                + "(nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos) "
                + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        Long id = jdbcTemplate.queryForObject(sql, Long.class,
                datos.nombreSolicitado(),
                datos.categoriaSolicitada(),
                datos.precioSolicitado(),
                datos.minJugadoresSolicitado(),
                datos.maxJugadoresSolicitado(),
                datos.duracionSolicitada());
        return id;
    }

    @Override
    public Optional<Juego> actualizar(long id, DatosJuego datos) {
        String sql = "UPDATE juegos SET nombre = ?, categoria = ?, precio_centimos = ?, "
                + "min_jugadores = ?, max_jugadores = ?, duracion_minutos = ? WHERE id = ?";
        int filas = jdbcTemplate.update(sql,
                datos.nombreSolicitado(),
                datos.categoriaSolicitada(),
                datos.precioSolicitado(),
                datos.minJugadoresSolicitado(),
                datos.maxJugadoresSolicitado(),
                datos.duracionSolicitada(),
                id);
        if (filas == 0) {
            return Optional.empty();
        }
        return buscarPorId(id);
    }

    @Override
    public boolean eliminar(long id) {
        String sql = "DELETE FROM juegos WHERE id = ?";
        return jdbcTemplate.update(sql, id) == 1;
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        // instr distingue mayusculas, minusculas y tildes, y no interpreta % ni _ como comodines
        String sql = COLUMNAS + "WHERE instr(nombre, ?) > 0 ORDER BY id";
        return aDominio(jdbcTemplate.query(sql, rowMapper, texto));
    }

    @Override
    public List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        String sql = COLUMNAS
                + "WHERE categoria = ? AND duracion_minutos <= ? "
                + "ORDER BY duracion_minutos, id";
        return aDominio(jdbcTemplate.query(sql, rowMapper, categoria, maxMinutos));
    }

    @Override
    public Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos) {
        String sql = COLUMNAS
                + "WHERE min_jugadores <= ? AND max_jugadores >= ? AND duracion_minutos <= ? "
                + "ORDER BY precio_centimos, id LIMIT 1";
        return primero(jdbcTemplate.query(sql, rowMapper, jugadores, jugadores, maxMinutos));
    }

    private List<Juego> aDominio(List<JuegoEntity> entidades) {
        List<Juego> juegos = new ArrayList<>();
        for (JuegoEntity entidad : entidades) {
            juegos.add(JuegoEntityMapper.toDomain(entidad));
        }
        return juegos;
    }

    private Optional<Juego> primero(List<JuegoEntity> entidades) {
        if (entidades.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(JuegoEntityMapper.toDomain(entidades.get(0)));
    }
}
