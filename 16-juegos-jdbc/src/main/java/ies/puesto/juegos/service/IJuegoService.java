package ies.puesto.juegos.service;

import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.ResumenCategoria;

import java.util.List;
import java.util.Optional;

public interface IJuegoService {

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
     * Da de alta un juego a partir de los datos ya validados.
     *
     * @param datos datos del juego que se quiere crear
     * @return el juego creado con el ID generado por la base de datos
     */
    Juego crear(DatosJuego datos);

    /**
     * Sustituye los datos del juego con el ID indicado.
     *
     * @param id    identificador del juego, tomado de la ruta
     * @param datos nuevos datos del juego, ya validados
     * @return el juego actualizado, o empty si el ID no existe
     */
    Optional<Juego> actualizar(long id, DatosJuego datos);

    /**
     * Borra el juego con el ID indicado.
     *
     * @param id identificador del juego a borrar
     * @return true si se borro, false si el ID no existe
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
     * empate gana el de menor ID.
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
