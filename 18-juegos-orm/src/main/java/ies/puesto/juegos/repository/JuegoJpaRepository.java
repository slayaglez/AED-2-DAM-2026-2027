package ies.puesto.juegos.repository;

import ies.puesto.juegos.entity.JuegoEntityOrm;
import ies.puesto.juegos.mapper.JuegoEntityOrmMapper;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository("juegoJpaRepository")
@Transactional(readOnly = true)
public class JuegoJpaRepository implements IJuegoRepository {

    private final IJuegoJpaSpringRepository jpaSpring;

    public JuegoJpaRepository(IJuegoJpaSpringRepository jpaSpring) {
        this.jpaSpring = jpaSpring;
    }

    @Override
    public List<Juego> listar() {
        List<JuegoEntityOrm> listEntityOrm = jpaSpring.findAll();
        return listEntityOrm.stream().map(JuegoEntityOrmMapper::toDomain).toList();
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        Optional<JuegoEntityOrm> juego = jpaSpring.findById(id);
        return juego.stream().map(JuegoEntityOrmMapper::toDomain).findFirst();
    }

    @Override
    @Transactional
    public long crear(DatosJuego datos) {
        JuegoEntityOrm entity = JuegoEntityOrmMapper.toEntity(datos);
        entity.setIdFila(null);
        entity = jpaSpring.saveAndFlush(entity);
        return entity.getIdFila();
    }

    @Override
    @Transactional
    public Optional<Juego> actualizar(long id, DatosJuego datos) {
        if (buscarPorId(id).isPresent()) return Optional.empty();
        JuegoEntityOrm entity = JuegoEntityOrmMapper.toEntity(datos);
        entity.setIdFila(id);
        jpaSpring.saveAndFlush(entity);
        return buscarPorId(id);
    }

    @Override
    @Transactional
    public boolean eliminar(long id) {
        jpaSpring.deleteById(id);
        return jpaSpring.findById(id).isEmpty();
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        List<JuegoEntityOrm> listEntityOrm = jpaSpring.findByNombreFila(texto);
        return listEntityOrm.stream().map(JuegoEntityOrmMapper::toDomain).toList();
    }

    @Override
    public List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
