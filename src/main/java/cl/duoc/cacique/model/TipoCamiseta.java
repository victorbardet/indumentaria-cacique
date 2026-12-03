package cl.duoc.cacique.model;

/** Tipos de camiseta y su límite de unidades activas en taller (R3). */
public enum TipoCamiseta {
    TITULAR("Titular (Blanca)", 10),
    ALTERNATIVA("Alternativa (Negra)", 6),
    ESPECIAL("Edición Especial (Centenario / Dorada)", 3);

    private final String etiqueta;
    private final int maxActivas;

    TipoCamiseta(String etiqueta, int maxActivas) {
        this.etiqueta = etiqueta;
        this.maxActivas = maxActivas;
    }

    public int getMaxActivas() {
        return maxActivas;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
