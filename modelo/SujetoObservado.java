package modelo;

import java.util.ArrayList;
import java.util.List;

/*
 * Observer desacopla las entidades y la lógica de negocio del sistema de notificaciones:
 * permite emitir alertas en tiempo real a distintos suscriptores sin modificar el código base
 * cuando se agregan nuevos canales de notificación.
 */
public class SujetoObservado {
    private final List<Observer> observadores = new ArrayList<>();

    public void suscribir(Observer observador) {
        if (observador == null) {
            throw new IllegalArgumentException("El observador no puede ser nulo.");
        }
        observadores.add(observador);
    }

    public void notificar(String contenido) {
        Mensaje mensaje = new Mensaje(contenido);
        for (Observer observador : List.copyOf(observadores)) {
            observador.actualizar(mensaje);
        }
    }
}
