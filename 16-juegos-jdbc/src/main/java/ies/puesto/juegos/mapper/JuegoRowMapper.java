package ies.puesto.juegos.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import ies.puesto.juegos.repository.entity.JuegoEntity;


public final class JuegoRowMapper  {
    public JuegoRowMapper() {}

    public static JuegoEntity mapRow(ResultSet rs, int numFila) {
        try {
            return new JuegoEntity(rs.getLong("id"),
                    rs.getString("nombre"),
                    rs.getString("categoria"),
                    rs.getInt("precio_centimos"),
                    rs.getInt("min_jugadores"),
                    rs.getInt("max_jugadores"),
                    rs.getInt("duracion_minutos"));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
