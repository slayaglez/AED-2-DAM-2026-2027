package ies.puesto.juegos.mapper;

import ies.puesto.juegos.model.ResumenCategoria;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public final class ResumenCategoriaRowMapper implements RowMapper<ResumenCategoria> {
    public ResumenCategoriaRowMapper() {}

    @Override
    public ResumenCategoria mapRow(ResultSet rs, int rowNum) {
        try {
            return new ResumenCategoria(rs.getString("categoria"), rs.getLong("total_juegos"));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
