package ies.puesto.juegos.repository;

import ies.puesto.juegos.mapper.JuegoDominioMapper;
import ies.puesto.juegos.mapper.JuegoEntityMapper;
import ies.puesto.juegos.mapper.JuegoRowMapper;
import ies.puesto.juegos.mapper.ResumenCategoriaRowMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.NuevoJuego;
import ies.puesto.juegos.model.ResumenCategoria;
import ies.puesto.juegos.repository.entity.JuegoEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository("juegoRepository")
public class JuegoJdbcRepository implements JuegoRepository {

    private final JdbcTemplate jdbc;
    private final JuegoRowMapper juegoRowMapper = new JuegoRowMapper();
    private final ResumenCategoriaRowMapper resumenRowMapper = new ResumenCategoriaRowMapper();

    public JuegoJdbcRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Juego> listar() {
        String query = "SELECT * FROM juegos ORDER BY id ASC";
        return jdbc.query(query, juegoRowMapper).stream().map(JuegoEntityMapper::toDomain).toList();
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        String query = "SELECT * FROM juegos WHERE id = ?";
        return jdbc.query(query, juegoRowMapper, id).stream().findFirst().map(JuegoEntityMapper::toDomain);
    }

    @Override
    public Juego crear(NuevoJuego juego) {
        String query = "INSERT INTO juegos (nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos) VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        JuegoEntity fila = JuegoEntityMapper.toEntity(JuegoDominioMapper.aJuego(juego));
        Long id = jdbc.queryForObject(query, Long.class, fila.getNombreFila(), fila.getCategoriaFila(), fila.getPrecioFila(), fila.getMinJugadoresFila(), fila.getMaxJugadoresFila(), fila.getDuracionFila());
        return new Juego(id, fila.getNombreFila(), fila.getCategoriaFila(), fila.getPrecioFila(), fila.getMinJugadoresFila(), fila.getMaxJugadoresFila(), fila.getDuracionFila());
    }

    @Override
    public boolean actualizar(Juego juego) {
        String query = "UPDATE juegos SET nombre = ?, categoria = ?, precio_centimos = ?, min_jugadores = ?, max_jugadores = ?, duracion_minutos = ? WHERE id = ?";
        JuegoEntity fila = JuegoEntityMapper.toEntity(juego);
        int filas = jdbc.update(query, fila.getNombreFila(), fila.getCategoriaFila(), fila.getPrecioFila(), fila.getMinJugadoresFila(), fila.getMaxJugadoresFila(), fila.getDuracionFila(), fila.getIdFila());
        return filas == 1;
    }

    @Override
    public boolean eliminar(long id) {
        String query = "DELETE FROM juegos WHERE id = ?";
        return jdbc.update(query, id) == 1;
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        String query = "SELECT * FROM juegos WHERE nombre LIKE ? ORDER BY nombre ASC, id ASC";
        return jdbc.query(query, juegoRowMapper, "%" + texto + "%").stream().map(JuegoEntityMapper::toDomain).toList();
    }

    @Override
    public List<Juego> buscarPorPrecioYDuracion(int desde, int hasta, int maxMinutos) {
        String query = "SELECT * FROM juegos WHERE precio_centimos BETWEEN ? AND ? AND duracion_minutos <= ? ORDER BY precio_centimos ASC, id ASC";
        return jdbc.query(query, juegoRowMapper, desde, hasta, maxMinutos).stream().map(JuegoEntityMapper::toDomain).toList();
    }

    @Override
    public List<Juego> buscarParaGrupo(int jugadores) {
        String query = "SELECT * FROM juegos WHERE min_jugadores <= ? AND max_jugadores >= ? ORDER BY duracion_minutos ASC, id ASC";
        return jdbc.query(query, juegoRowMapper, jugadores, jugadores).stream().map(JuegoEntityMapper::toDomain).toList();
    }

    @Override
    public Optional<Juego> buscarMasCortoDeCategoria(String categoria) {
        String query = "SELECT * FROM juegos WHERE categoria = ? ORDER BY duracion_minutos ASC, id ASC LIMIT 1";
        return jdbc.query(query, juegoRowMapper, categoria).stream().findFirst().map(JuegoEntityMapper::toDomain);
    }

    @Override
    public List<ResumenCategoria> buscarCategoriasConMinimoDeJuegos(int minimo) {
        String query = "SELECT categoria, COUNT(*) AS total_juegos FROM juegos GROUP BY categoria HAVING COUNT(*) >= ? ORDER BY total_juegos DESC, categoria ASC";
        return jdbc.query(query, resumenRowMapper, minimo);
    }
}
