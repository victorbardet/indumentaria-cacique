package cl.duoc.cacique.model;

import cl.duoc.cacique.util.Validador;

import java.util.List;
import java.util.regex.Pattern;

/** Edición Especial (Centenario / Dorada). Servicio: $22.000 + $8.000 si la caja es de lujo. */
public class EdicionEspecial extends Camiseta {

    public static final int PRECIO_BASE = 22_000;
    public static final int RECARGO_CAJA_LUJO = 8_000;
    public static final List<String> CAJAS = List.of("estándar", "de lujo");
    private static final Pattern PATRON = Pattern.compile("^[A-Z]{3}[0-9]{2}$");

    private int serie;
    private String caja;

    public EdicionEspecial(String identificador, Talla talla, int anio, int dorsal, Hincha hincha,
                           int serie, String caja) {
        super(identificador, talla, anio, dorsal, hincha);
        setSerie(serie);
        setCaja(caja);
    }

    public int getSerie() { return serie; }

    public void setSerie(int serie) {
        this.serie = Validador.rango(serie, 1, 1925, "La serie limitada");
    }

    public String getCaja() { return caja; }

    public void setCaja(String caja) {
        if (caja == null || !CAJAS.contains(caja)) {
            throw new IllegalArgumentException("Seleccione el tipo de caja (estándar / de lujo).");
        }
        this.caja = caja;
    }

    @Override public TipoCamiseta getTipo() { return TipoCamiseta.ESPECIAL; }

    @Override public int calcularServicio() {
        return PRECIO_BASE + ("de lujo".equals(caja) ? RECARGO_CAJA_LUJO : 0);
    }

    @Override public String describirPersonalizacion() {
        return "serie N° " + serie + ", caja " + caja;
    }

    @Override protected Pattern getPatronIdentificador() { return PATRON; }
    @Override protected String getFormatoIdentificador() { return "LLLNN"; }
}
