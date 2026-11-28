package modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Mensaje {
    private final String contenido;
    private final String fechaHora;

    public Mensaje(String contenido) {
        this.contenido = contenido;
        this.fechaHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public String getContenido() { return contenido; }
    public String getFechaHora() { return fechaHora; }

    @Override
    public String toString() {
        return "[" + fechaHora + "] " + contenido;
    }
}
