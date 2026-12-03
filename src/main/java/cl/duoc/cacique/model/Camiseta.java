package cl.duoc.cacique.model;

import cl.duoc.cacique.util.Validador;

import java.util.regex.Pattern;

/**
 * Entidad principal  (C1). Clase abstracta: cada tipo define su propio cálculo de servicio (C2),
 * formato de identificador  (C5) y descripción de la personalización.
 *
 * Comportamiento común  (C3): calcularServicio(), describirPersonalizacion() y
 * un único flujo de estados  (EstadoPedido) para todas las camisetas.
 */
public abstract class Camiseta implements Estampable {

    public static final int ANIO_MIN = 1925;
    public static final int ANIO_MAX = 2026;

    private int id;
    private String identificador;
    private Talla talla;
    private int anio;
    private int dorsal;
    private Hincha hincha;
    private EstadoPedido estado = EstadoPedido.RECIBIDA;

    protected Camiseta(String identificador, Talla talla, int anio, int dorsal, Hincha hincha) {
        setIdentificador(identificador);
        setTalla(talla);
        setAnio(anio);
        setDorsal(dorsal);
        setHincha(hincha);
    }

    // ---- comportamiento polimórfico ----
    public abstract TipoCamiseta getTipo();

    /** Precio del servicio de estampado (C2). */
    @Override
    public abstract int calcularServicio();

    /** Texto con los datos propios del tipo (para la tabla). */
    @Override
    public abstract String describirPersonalizacion();

    /** Expresión regular del identificador permitido (C5). */
    protected abstract Pattern getPatronIdentificador();

    /** Texto de ayuda con el formato del identificador. */
    protected abstract String getFormatoIdentificador();

    // ---- comportamiento común ----
    public boolean estaActiva() {
        return estado != EstadoPedido.ENTREGADA;
    }

    /** Búsqueda por identificador, RUT o nombre del cliente (vacío = coincide siempre). */
    public boolean coincide(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String t = texto.trim().toLowerCase();
        return identificador.toLowerCase().contains(t)
                || hincha.getRut().toLowerCase().contains(t)
                || hincha.getNombre().toLowerCase().contains(t);
    }

    /** Sobrecarga: además de la búsqueda, exige un tipo de camiseta determinado. */
    public boolean coincide(String texto, TipoCamiseta tipo) {
        return getTipo() == tipo && coincide(texto);
    }

    // ---- getters / setters con validación ----
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getIdentificador() { return identificador; }

    public void setIdentificador(String identificador) {
        String valor = identificador == null ? "" : identificador.trim().toUpperCase();
        if (!getPatronIdentificador().matcher(valor).matches()) {
            throw new IllegalArgumentException("Identificador inválido para " + getTipo()
                    + ". Formato: " + getFormatoIdentificador() + " (L = letra, N = número).");
        }
        this.identificador = valor;
    }

    public Talla getTalla() { return talla; }

    public void setTalla(Talla talla) {
        if (talla == null) throw new IllegalArgumentException("Seleccione la talla.");
        this.talla = talla;
    }

    public int getAnio() { return anio; }

    public void setAnio(int anio) {
        this.anio = Validador.rango(anio, ANIO_MIN, ANIO_MAX, "El año del modelo");
    }

    public int getDorsal() { return dorsal; }

    public void setDorsal(int dorsal) {
        this.dorsal = Validador.rango(dorsal, 1, 99, "El dorsal");
    }

    public Hincha getHincha() { return hincha; }

    public void setHincha(Hincha hincha) {
        if (hincha == null) throw new IllegalArgumentException("El cliente es obligatorio.");
        this.hincha = hincha;
        hincha.agregarCamiseta(this);   // relación uno a muchos
    }

    public EstadoPedido getEstado() { return estado; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }
}
