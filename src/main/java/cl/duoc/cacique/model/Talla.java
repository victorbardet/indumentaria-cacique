package cl.duoc.cacique.model;

public enum Talla {
    S, M, L, XL;

    public static Talla desde(String texto) {
        try {
            return valueOf(texto.trim().toUpperCase());
        } catch (Exception e) {
            throw new IllegalArgumentException("La talla debe ser S, M, L o XL.");
        }
    }
}
