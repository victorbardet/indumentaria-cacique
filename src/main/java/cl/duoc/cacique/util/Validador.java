package cl.duoc.cacique.util;

import java.util.regex.Pattern;

/** Validaciones reutilizables. Lanzan IllegalArgumentException con mensajes claros para el usuario. */
public class Validador {

    private static final Pattern NOMBRE = Pattern.compile("^[\\p{L}]+([ '\\-][\\p{L}]+)+$");
    private static final Pattern TELEFONO = Pattern.compile("^[0-9]{9}$");

    private Validador() {
    }

    /** Valida el RUT con módulo 11 y lo devuelve normalizado (ej. 12345678-5). */
    public static String rut(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El RUT es obligatorio.");
        }
        String limpio = texto.replace(".", "").replace("-", "").trim().toUpperCase();
        if (!limpio.matches("^[0-9]{7,8}[0-9K]$")) {
            throw new IllegalArgumentException("El RUT no tiene un formato válido (ej: 12345678-5).");
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dv = limpio.charAt(limpio.length() - 1);
        if (calcularDv(cuerpo) != dv) {
            throw new IllegalArgumentException("El RUT es inválido (dígito verificador incorrecto).");
        }
        return cuerpo + "-" + dv;
    }

    private static char calcularDv(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int r = 11 - (suma % 11);
        if (r == 11) return '0';
        if (r == 10) return 'K';
        return (char) ('0' + r);
    }

    public static String nombre(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio.");
        }
        String limpio = texto.trim().replaceAll("\\s+", " ");
        if (limpio.length() > 100 || !NOMBRE.matcher(limpio).matches()) {
            throw new IllegalArgumentException("Ingrese nombre y apellido (solo letras, máximo 100 caracteres).");
        }
        return limpio;
    }

    public static String telefono(String texto) {
        if (texto == null || !TELEFONO.matcher(texto.trim()).matches()) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        return texto.trim();
    }

    public static int rango(int valor, int min, int max, String campo) {
        if (valor < min || valor > max) {
            throw new IllegalArgumentException(campo + " debe estar entre " + min + " y " + max + ".");
        }
        return valor;
    }

    /** Sobrecarga: valida el largo de un texto y lo devuelve sin espacios sobrantes. */
    public static String rango(String texto, int min, int max, String campo) {
        String limpio = texto == null ? "" : texto.trim();
        if (limpio.length() < min || limpio.length() > max) {
            throw new IllegalArgumentException(campo + " debe tener entre " + min + " y " + max + " caracteres.");
        }
        return limpio;
    }
}
