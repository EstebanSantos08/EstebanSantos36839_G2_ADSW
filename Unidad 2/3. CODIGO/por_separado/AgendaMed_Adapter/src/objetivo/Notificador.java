package objetivo;

/** Interfaz Target unificada para notificaciones por Correo y SMS (RF-CIT-08, RF-DIS-05). */
public interface Notificador {
    String getCanal();
    boolean enviar(String destino, String asunto, String mensaje);
}
