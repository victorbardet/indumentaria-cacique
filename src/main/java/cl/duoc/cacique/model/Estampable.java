package cl.duoc.cacique.model;

/** Contrato común (C3) de todo producto que pasa por el servicio de estampado. */
public interface Estampable {

    /** Valor del servicio de estampado en pesos. */
    int calcularServicio();

    /** Texto con la personalización que lleva el producto. */
    String describirPersonalizacion();
}
