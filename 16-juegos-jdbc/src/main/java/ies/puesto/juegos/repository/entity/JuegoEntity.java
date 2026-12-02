package ies.puesto.juegos.repository.entity;

public record JuegoEntity(long idFila, String nombreFila, String categoriaFila, int precioFila, int minJugadoresFila,
                          int maxJugadoresFila, int duracionFila) {
}
