package cl.duoc.cacique.dao;

import cl.duoc.cacique.model.Camiseta;
import cl.duoc.cacique.model.EstadoPedido;
import cl.duoc.cacique.model.Hincha;
import cl.duoc.cacique.model.TipoCamiseta;

import java.sql.SQLException;
import java.util.List;

/** Contrato de acceso a datos de camisetas y sus clientes. */
public interface CamisetaDAO {

    List<Camiseta> listar() throws SQLException;

    void insertar(Camiseta camiseta) throws SQLException;

    /** Actualiza los datos de la camiseta; el identificador y el tipo no se modifican. */
    void actualizar(Camiseta camiseta) throws SQLException;

    void actualizarEstado(int id, EstadoPedido estado) throws SQLException;

    void eliminar(int id) throws SQLException;

    int contarPorCliente(String rut) throws SQLException;

    int contarActivasPorTipo(TipoCamiseta tipo) throws SQLException;

    boolean existeIdentificador(String identificador) throws SQLException;

    Hincha buscarHincha(String rut) throws SQLException;
}
