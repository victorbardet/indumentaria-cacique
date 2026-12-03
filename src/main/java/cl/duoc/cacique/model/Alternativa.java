package cl.duoc.cacique.model;

import cl.duoc.cacique.util.Validador;

import java.util.List;
import java.util.regex.Pattern;

/** Camiseta Alternativa (Negra). Servicio: $14.000 + $4.000 si es manga larga. */
public class Alternativa extends Camiseta {

    public static final int PRECIO_BASE = 14_000;
    public static final int RECARGO_MANGA_LARGA = 4_000;
    public static final List<String> MANGAS = List.of("corta", "larga");
    private static final Pattern PATRON = Pattern.compile("^([A-Z]{4}[0-9]{2}|[A-Z]{2}[0-9]{4})$");

    private String manga;
    private String nombreDorsal;

    public Alternativa(String identificador, Talla talla, int anio, int dorsal, Hincha hincha,
                       String manga, String nombreDorsal) {
        super(identificador, talla, anio, dorsal, hincha);
        setManga(manga);
        setNombreDorsal(nombreDorsal);
    }

    public String getManga() { return manga; }

    public void setManga(String manga) {
        if (manga == null || !MANGAS.contains(manga)) {
            throw new IllegalArgumentException("Seleccione el tipo de manga (corta / larga).");
        }
        this.manga = manga;
    }

    public String getNombreDorsal() { return nombreDorsal; }

    public void setNombreDorsal(String nombreDorsal) {
        this.nombreDorsal = Validador.rango(nombreDorsal, 3, 15, "El nombre del dorsal").toUpperCase();
    }

    @Override public TipoCamiseta getTipo() { return TipoCamiseta.ALTERNATIVA; }

    @Override public int calcularServicio() {
        return PRECIO_BASE + ("larga".equals(manga) ? RECARGO_MANGA_LARGA : 0);
    }

    @Override public String describirPersonalizacion() {
        return "manga " + manga + ", nombre \"" + nombreDorsal + "\"";
    }

    @Override protected Pattern getPatronIdentificador() { return PATRON; }
    @Override protected String getFormatoIdentificador() { return "LLLLNN o LLNNNN"; }
}
