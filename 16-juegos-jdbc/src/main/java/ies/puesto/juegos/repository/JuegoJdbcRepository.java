package ies.puesto.juegos.repository;

import ies.puesto.juegos.mapper.JuegoDominioMapper;
import ies.puesto.juegos.mapper.JuegoEntityMapper;
import ies.puesto.juegos.mapper.JuegoRowMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.NuevoJuego;
import ies.puesto.juegos.model.ResumenCategoria;
import ies.puesto.juegos.repository.entity.JuegoEntity;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository("juegoRepository")
public class JuegoJdbcRepository implements JuegoRepository {

    private final JdbcTemplate jdbc;

    public JuegoJdbcRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }
        
    @Override
    public List<Juego> listar() {
        String query = "SELECT * FROM juegos ORDER BY nombre ASC";
        return jdbc.query(query, JuegoRowMapper::mapRow).stream().map(JuegoEntityMapper::toDomain).toList();
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        String query = "SELECT * FROM juegos WHERE id = ?";
        return jdbc.query(query, JuegoRowMapper::mapRow, id).stream().findFirst().map(JuegoEntityMapper::toDomain);
    }

    @Override
    public Juego crear(NuevoJuego juego) {
        String query = "INSERT INTO juegos (nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos) VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        JuegoEntity fila = JuegoEntityMapper.toEntity(JuegoDominioMapper.aJuego(juego));
        Long id = jdbc.queryForObject(query, Long.class, fila.nombreFila(), fila.categoriaFila(), fila.precioFila(), fila.minJugadoresFila(), fila.maxJugadoresFila(), fila.duracionFila());
        return new Juego(id, fila.nombreFila(), fila.categoriaFila(), fila.precioFila(), fila.minJugadoresFila(), fila.maxJugadoresFila(), fila.duracionFila());
    }

    @Override
    public boolean actualizar(Juego juego) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public boolean eliminar(long id) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public List<Juego> buscarPorPrecioYDuracion(int desde, int hasta, int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public List<Juego> buscarParaGrupo(int jugadores) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Optional<Juego> buscarMasCortoDeCategoria(String categoria) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public List<ResumenCategoria> buscarCategoriasConMinimoDeJuegos(int minimo) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
