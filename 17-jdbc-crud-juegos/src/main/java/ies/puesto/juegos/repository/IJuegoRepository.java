package ies.puesto.juegos.repository;

import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a los juegos guardados en la tabla juegos de SQLite.
 * <p>
 * Es la unica capa que ejecuta SQL. Los valores de entrada se enlazan como parametros
 * y el filtrado, la ordenacion, los desempates y el limite de filas se resuelven en la
 * propia consulta. Los resultados se devuelven ya convertidos a objetos de dominio.
 */
public interface IJuegoRepository {

    /**
     * Lee todos los juegos ordenados por ID ascendente.
     *
     * @return lista con todos los juegos; lista vacia si la tabla no tiene filas
     */
    List<Juego> listar();

    /**
     * Busca el juego con el ID indicado.
     *
     * @param id ID del juego
     * @return el juego encontrado, u Optional vacio si no existe ninguna fila con ese ID
     */
    Optional<Juego> buscarPorId(long id);

    /**
     * Inserta un juego nuevo con los seis valores recibidos.
     *
     * @param datos valores del juego, ya validados
     * @return ID generado por SQLite para la fila insertada
     */
    long crear(DatosJuego datos);

    /**
     * Sustituye los seis valores del juego con el ID indicado, conservando su ID.
     *
     * @param id    ID del juego que se actualiza
     * @param datos nuevos valores del juego, ya validados
     * @return el juego tal como queda guardado, u Optional vacio si no existe ese ID
     *         y por tanto no se ha modificado ninguna fila
     */
    Optional<Juego> actualizar(long id, DatosJuego datos);

    /**
     * Borra el juego con el ID indicado.
     *
     * @param id ID del juego
     * @return true si se ha eliminado una fila; false si no existia ningun juego con ese ID
     */
    boolean eliminar(long id);

    /**
     * Busca los juegos cuyo nombre contiene el texto como fragmento literal, en cualquier posicion.
     * La comparacion distingue mayusculas, minusculas y tildes, y los caracteres % y _ se tratan
     * como texto normal, no como comodines.
     *
     * @param texto fragmento que se busca en el nombre
     * @return juegos que coinciden ordenados por ID ascendente; lista vacia si no coincide ninguno
     */
    List<Juego> buscarPorNombre(String texto);

    /**
     * Busca los juegos de la categoria exacta cuya duracion es menor o igual que el maximo.
     *
     * @param categoria  categoria exacta del juego
     * @param maxMinutos duracion maxima en minutos, incluida
     * @return juegos que coinciden ordenados por duracion ascendente y, si empatan, por ID ascendente;
     *         lista vacia si no coincide ninguno
     */
    List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos);

    /**
     * Elige el juego mas barato que admite al grupo y dura como maximo los minutos indicados.
     * Un juego admite al grupo si jugadores esta entre min_jugadores y max_jugadores, ambos incluidos.
     * La consulta devuelve como maximo una fila.
     *
     * @param jugadores  numero de jugadores del grupo
     * @param maxMinutos duracion maxima en minutos, incluida
     * @return el juego de menor precio y, si hay empate, el de menor ID;
     *         Optional vacio si ningun juego cumple los filtros
     */
    Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos);
}
