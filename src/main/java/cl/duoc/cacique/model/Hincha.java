package cl.duoc.cacique.model;

import cl.duoc.cacique.util.Validador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Cliente (C4). Un hincha puede tener varias camisetas asociadas. */
public class Hincha {
    private final String rut;
    private String nombre;
    private String telefono;
    private final List<Camiseta> camisetas = new ArrayList<>();

    public Hincha(String rut, String nombre, String telefono) {
        this.rut = Validador.rut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getRut() { return rut; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }

    public void setNombre(String nombre) { this.nombre = Validador.nombre(nombre); }
    public void setTelefono(String telefono) { this.telefono = Validador.telefono(telefono); }

    /** Asocia una camiseta al hincha (sin duplicarla). */
    public void agregarCamiseta(Camiseta camiseta) {
        if (camiseta != null && !camisetas.contains(camiseta)) {
            camisetas.add(camiseta);
        }
    }

    public List<Camiseta> getCamisetas() {
        return Collections.unmodifiableList(camisetas);
    }

    public int cantidadCamisetas() {
        return camisetas.size();
    }
}
