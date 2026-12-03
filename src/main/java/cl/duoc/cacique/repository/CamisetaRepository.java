package cl.duoc.cacique.repository;

import cl.duoc.cacique.dao.CamisetaDAO;
import cl.duoc.cacique.exception.ReglaNegocioException;
import cl.duoc.cacique.model.Camiseta;
import cl.duoc.cacique.model.EstadoPedido;
import cl.duoc.cacique.model.Hincha;
import cl.duoc.cacique.model.TipoCamiseta;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Centraliza las operaciones sobre las camisetas y valida las reglas de negocio.
public class CamisetaRepository {

    public static final int MAX_CAMISETAS_POR_CLIENTE = 3;

    private final CamisetaDAO dao;
    private final List<Camiseta> camisetas = new ArrayList<>();

    public CamisetaRepository(CamisetaDAO dao) {
        this.dao = dao;
    }

    public void cargar() throws SQLException {
        List<Camiseta> desdeBD = dao.listar();
        camisetas.clear();
        camisetas.addAll(desdeBD);
    }

    public List<Camiseta> getCamisetas() {
        return Collections.unmodifiableList(camisetas);
    }

    public int cantidadActivas(TipoCamiseta tipo) {
        int total = 0;
        for (Camiseta c : camisetas) {
            if (c.getTipo() == tipo && c.estaActiva()) {
                total++;
            }
        }
        return total;
    }

    public int valorTotal() {
        int suma = 0;
        for (Camiseta c : camisetas) {
            suma += c.calcularServicio();
        }
        return suma;
    }

    public Hincha buscarHincha(String rut) throws SQLException {
        return dao.buscarHincha(rut);
    }

    public void registrar(Camiseta c) throws SQLException {
        String rut = c.getHincha().getRut();
        if (dao.contarPorCliente(rut) >= MAX_CAMISETAS_POR_CLIENTE) {
            throw new ReglaNegocioException("El cliente ya tiene " + MAX_CAMISETAS_POR_CLIENTE
                    + " camisetas registradas (máximo permitido).");
        }
        TipoCamiseta tipo = c.getTipo();
        if (dao.contarActivasPorTipo(tipo) >= tipo.getMaxActivas()) {
            throw new ReglaNegocioException("El taller ya tiene " + tipo.getMaxActivas()
                    + " camisetas activas del tipo " + tipo + " (máximo permitido).");
        }
        if (dao.existeIdentificador(c.getIdentificador())) {
            throw new ReglaNegocioException("El identificador " + c.getIdentificador() + " ya existe.");
        }
        dao.insertar(c);
        cargar();
    }

    public void actualizar(Camiseta c) throws SQLException {
        Camiseta actual = buscarPorId(c.getId());
        if (actual == null) {
            throw new ReglaNegocioException("La camiseta ya no existe en el sistema.");
        }
        if (!actual.estaActiva()) {
            throw new ReglaNegocioException("No se puede editar una camiseta ya entregada.");
        }
        dao.actualizar(c);
        cargar();
    }

    public void eliminar(Camiseta c) throws SQLException {
        if (!c.estaActiva()) {
            throw new ReglaNegocioException("No se puede eliminar una camiseta ya entregada.");
        }
        dao.eliminar(c.getId());
        cargar();
    }

    public void avanzarEstado(Camiseta c) throws SQLException {
        EstadoPedido siguiente = c.getEstado().siguiente();
        if (siguiente == null) {
            throw new ReglaNegocioException("La camiseta ya fue entregada; no hay un estado siguiente.");
        }
        dao.actualizarEstado(c.getId(), siguiente);
        cargar();
    }

    private Camiseta buscarPorId(int id) {
        for (Camiseta c : camisetas) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }
}