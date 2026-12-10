package modelo;

/**
 * Estados oficiales del ciclo de vida de una cita en AgendaMed Renacer (RNF-06).
 */
public enum EstadoCita {
    PRE_RESERVADA,
    PENDIENTE_PAGO,
    CONFIRMADA,
    EXPIRADA,
    CANCELADA,
    CANCELADA_CENTRO,
    ATENDIDA,
    AUSENTE
}
