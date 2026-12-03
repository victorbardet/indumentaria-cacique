package cl.duoc.cacique.model;

import cl.duoc.cacique.util.Validador;

import java.util.List;
import java.util.regex.Pattern;

/** Camiseta Titular (Blanca). Servicio: $12.000 + $3.500 por parche. */
public class Titular extends Camiseta {

    public static final int PRECIO_BASE = 12_000;
    public static final int PRECIO_PARCHE = 3_500;
    public static final List<String> TIPOGRAFIAS = List.of("liga nacional", "copa internacional");
    private static final Pattern PATRON = Pattern.compile("^([A-Z]{4}[0-9]{2}|[A-Z]{2}[0-9]{4})$");

    private int parches;
    private String tipografia;

    public Titular(String identificador, Talla talla, int anio, int dorsal, Hincha hincha,
                   int parches, String tipografia) {
        super(identificador, talla, anio, dorsal, hincha);
        setParches(parches);
        setTipografia(tipografia);
    }

    public int getParches() { return parches; }

    public void setParches(int parches) {
        this.parches = Validador.rango(parches, 0, 4, "La cantidad de parches");
    }

    public String getTipografia() { return tipografia; }

    public void setTipografia(String tipografia) {
        if (tipografia == null || !TIPOGRAFIAS.contains(tipografia)) {
            throw new IllegalArgumentException("Seleccione la tipografía (liga nacional / copa internacional).");
        }
        this.tipografia = tipografia;
    }

    @Override public TipoCamiseta getTipo() { return TipoCamiseta.TITULAR; }

    @Override public int calcularServicio() { return PRECIO_BASE + PRECIO_PARCHE * parches; }

    @Override public String describirPersonalizacion() {
        return parches + " parche(s), tipografía " + tipografia;
    }

    @Override protected Pattern getPatronIdentificador() { return PATRON; }
    @Override protected String getFormatoIdentificador() { return "LLLLNN o LLNNNN"; }
}
