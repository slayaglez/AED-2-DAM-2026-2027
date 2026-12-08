package ies.puesto.juegos.repository;

import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.NuevoJuego;
import ies.puesto.juegos.model.ResumenCategoria;
import java.util.List;
import java.util.Optional;

public interface JuegoRepository {

    /**
     * Obtiene todos los juegos del catalogo.
     *
     * @return lista ordenada por ID ascendente, vacia si no hay juegos
     */
    List<Juego> listar();

    /**
     * Busca un juego por su identificador.
     *
     * @param id identificador del juego
     * @return el juego encontrado, o empty si no existe
     */
    Optional<Juego> buscarPorId(long id);

    /**
     * Inserta un juego nuevo. SQLite genera el ID y se recupera en la misma operacion.
     *
     * @param juego datos del juego que aun no tiene identificador
     * @return el juego guardado con su ID generado
     */
    Juego crear(NuevoJuego juego);

    /**
     * Sustituye los datos del juego cuyo ID coincide con el del juego recibido.
     *
     * @param juego juego con el ID a modificar y sus nuevos datos
     * @return true si se actualizo una fila, false si el ID no existe
     */
    boolean actualizar(Juego juego);

    /**
     * Borra el juego con el ID indicado.
     *
     * @param id identificador del juego a borrar
     * @return true si se borro una fila, false si el ID no existe
     */
    boolean eliminar(long id);

    /**
     * Busqueda 1: juegos cuyo nombre contiene el texto en cualquier posicion.
     *
     * @param texto fragmento del nombre, sin los comodines % ni _
     * @return lista ordenada por nombre e ID ascendentes, vacia si no hay coincidencias
     */
    List<Juego> buscarPorNombre(String texto);

    /**
     * Busqueda 2: juegos con precio dentro de un intervalo y duracion limitada.
     *
     * @param desde      precio minimo en centimos, incluido
     * @param hasta      precio maximo en centimos, incluido
     * @param maxMinutos duracion maxima en minutos, incluida
     * @return lista ordenada por precio e ID ascendentes, vacia si no hay coincidencias
     */
    List<Juego> buscarPorPrecioYDuracion(int desde, int hasta, int maxMinutos);

    /**
     * Busqueda 3: juegos que admiten un grupo de ese tamano, es decir, con
     * jugadores entre min_jugadores y max_jugadores, ambos incluidos.
     *
     * @param jugadores numero de personas del grupo
     * @return lista ordenada por duracion e ID ascendentes, vacia si no hay coincidencias
     */
    List<Juego> buscarParaGrupo(int jugadores);

    /**
     * Busqueda 4: el juego de menor duracion de una categoria exacta. Si hay
     * empate gana el de menor ID. La consulta recupera como maximo una fila.
     *
     * @param categoria nombre exacto de la categoria
     * @return el juego mas corto, o empty si la categoria no tiene juegos
     */
    Optional<Juego> buscarMasCortoDeCategoria(String categoria);

    /**
     * Busqueda 5: numero de juegos por categoria, conservando solo las categorias
     * con al menos minimo juegos.
     *
     * @param minimo cantidad minima de juegos que debe tener la categoria (1 o mas)
     * @return lista ordenada por cantidad descendente y categoria ascendente,
     *         vacia si ninguna categoria llega al minimo
     */
    List<ResumenCategoria> buscarCategoriasConMinimoDeJuegos(int minimo);
}
