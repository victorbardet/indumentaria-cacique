package cl.duoc.cacique.model;

/** Flujo de estados (C6): Recibida -> En estampado -> Lista para retiro -> Entregada. */
public enum EstadoPedido {
    RECIBIDA("Recibida"),
    EN_ESTAMPADO("En estampado"),
    LISTA_PARA_RETIRO("Lista para retiro"),
    ENTREGADA("Entregada");

    private final String texto;

    EstadoPedido(String texto) {
        this.texto = texto;
    }

    public String getTexto() {
        return texto;
    }

    /** Siguiente estado del flujo, o null si ya está Entregada. */
    public EstadoPedido siguiente() {
        return ordinal() == values().length - 1 ? null : values()[ordinal() + 1];
    }

    public static EstadoPedido desdeTexto(String texto) {
        for (EstadoPedido e : values()) {
            if (e.texto.equalsIgnoreCase(texto)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado desconocido: " + texto);
    }

    @Override
    public String toString() {
        return texto;
    }
}
