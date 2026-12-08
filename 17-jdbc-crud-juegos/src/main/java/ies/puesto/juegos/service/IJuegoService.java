package ies.puesto.juegos.service;

import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;

import java.util.List;
import java.util.Optional;

/**
 * Casos de uso del catalogo de juegos de mesa.
 * <p>
 * Lo usa el controlador y delega la persistencia en el repositorio. Recibe datos ya
 * validados por el controlador y trabaja siempre con objetos de dominio.
 */
public interface IJuegoService {

    /**
     * Obtiene todos los juegos del catalogo ordenados por ID ascendente.
     *
     * @return lista con todos los juegos; lista vacia si el catalogo esta vacio
     */
    List<Juego> listar();

    /**
     * Obtiene el juego con el ID indicado.
     *
     * @param id ID del juego
     * @return el juego encontrado, u Optional vacio si no existe
     */
    Optional<Juego> buscarPorId(long id);

    /**
     * Da de alta un juego nuevo y construye el juego completo con el ID generado por SQLite.
     *
     * @param datos valores del juego, ya validados
     * @return el juego guardado, con su ID generado
     */
    Juego crear(DatosJuego datos);

    /**
     * Sustituye los seis valores del juego con el ID indicado, conservando su ID.
     *
     * @param id    ID del juego que se actualiza
     * @param datos nuevos valores del juego, ya validados
     * @return el juego actualizado, u Optional vacio si no existe ese ID
     */
    Optional<Juego> actualizar(long id, DatosJuego datos);

    /**
     * Elimina el juego con el ID indicado.
     *
     * @param id ID del juego
     * @return true si se ha eliminado el juego; false si no existia
     */
    boolean eliminar(long id);

    /**
     * Busca los juegos cuyo nombre contiene el texto como fragmento literal, distinguiendo
     * mayusculas, minusculas y tildes. Los caracteres % y _ se tratan como texto normal.
     *
     * @param texto fragmento que se busca en el nombre
     * @return juegos que coinciden ordenados por ID ascendente; lista vacia si no coincide ninguno
     */
    List<Juego> buscarPorNombre(String texto);

    /**
     * Busca los juegos de la categoria exacta que duran como maximo los minutos indicados.
     *
     * @param categoria  categoria exacta del juego
     * @param maxMinutos duracion maxima en minutos, incluida
     * @return juegos que coinciden ordenados por duracion ascendente y, si empatan, por ID ascendente;
     *         lista vacia si no coincide ninguno
     */
    List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos);

    /**
     * Elige el juego mas barato que admite al grupo (jugadores entre el minimo y el maximo del juego,
     * ambos incluidos) y que dura como maximo los minutos indicados.
     *
     * @param jugadores  numero de jugadores del grupo
     * @param maxMinutos duracion maxima en minutos, incluida
     * @return el juego de menor precio y, si hay empate, el de menor ID;
     *         Optional vacio si ningun juego cumple los filtros
     */
    Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos);
}
