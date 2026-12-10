package patron.adapter;

public interface Notificador {
    boolean enviar(String destino, String asunto, String mensaje);
}
