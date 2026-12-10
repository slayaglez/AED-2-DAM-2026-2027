package ies.puesto.juegos.repository;

import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;

import java.util.List;
import java.util.Optional;

public interface IJuegoRepository {

    /**
     * Lista todos los juegos
     * @return
     */
    List<Juego> listar();

    /**
     * Busca por ID
     * @param id identificador
     * @return Optional vacio si no existe
     */
    Optional<Juego> buscarPorId(long id);

    /**
     * Crea un juego sin ID
     * @param datos datos de un juego
     * @return el ID generado
     */
    long crear(DatosJuego datos);

    /**
     * Actualiza un juego
     * @param id El ID del juego a actualizar
     * @param datos los datos del juego
     * @return Optional vacio si no existe
     */
    Optional<Juego> actualizar(long id, DatosJuego datos);

    /**
     * Elimina un juego por su ID
     * @param id identificador
     * @return True / False si pudo o no
     */
    boolean eliminar(long id);

    /**
     * Busca un juego por su nombre
     * @param texto el nombre del juego
     * @return Lista de juegos con dicho nombre
     */
    List<Juego> buscarPorNombre(String texto);

    /**
     * Busca una lista de juegos por categoria con limite de duracion
     * @param categoria categoria
     * @param maxMinutos maximo de minutos
     * @return lista de juegos
     */
    List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos);

    /**
     * Devuelve el juego más barato que cumpla con los filtros
     * @param jugadores jugadores
     * @param maxMinutos maximo minutos
     * @return Optional vacio si no existe
     */
    Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos);
}
