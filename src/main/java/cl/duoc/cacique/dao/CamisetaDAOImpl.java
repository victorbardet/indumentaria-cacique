package cl.duoc.cacique.dao;

import cl.duoc.cacique.conexion.ConexionBD;
import cl.duoc.cacique.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Implementación JDBC (MySQL) del DAO. Todas las sentencias son parametrizadas. El eliminar borra en cascada las tablas de subtipo. */
public class CamisetaDAOImpl implements CamisetaDAO {

    private static final String SELECT_BASE =
            "SELECT c.id, c.identificador, c.tipo, c.talla, c.anio, c.dorsal, c.estado, c.rut_hincha, "
            + "h.nombre, h.telefono, t.parches, t.tipografia, a.manga, a.nombre_dorsal, e.serie, e.caja "
            + "FROM camiseta c JOIN hincha h ON h.rut = c.rut_hincha "
            + "LEFT JOIN titular t ON t.id_camiseta = c.id "
            + "LEFT JOIN alternativa a ON a.id_camiseta = c.id "
            + "LEFT JOIN especial e ON e.id_camiseta = c.id ";

    // ---------- SELECT ----------
    @Override
    public List<Camiseta> listar() throws SQLException {
        List<Camiseta> lista = new ArrayList<>();
        Map<String, Hincha> hinchas = new HashMap<>();   // un mismo objeto Hincha por RUT
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(SELECT_BASE + "ORDER BY c.id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String rut = rs.getString("rut_hincha");
                Hincha h = hinchas.get(rut);
                if (h == null) {
                    h = new Hincha(rut, rs.getString("nombre"), rs.getString("telefono"));
                    hinchas.put(rut, h);
                }
                lista.add(mapear(rs, h));
            }
        }
        return lista;
    }

    @Override
    public Hincha buscarHincha(String rut) throws SQLException {
        String sql = "SELECT rut, nombre, telefono FROM hincha WHERE rut = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Hincha(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
                }
                return null;
            }
        }
    }

    @Override
    public int contarPorCliente(String rut) throws SQLException {
        return contar("SELECT COUNT(*) FROM camiseta WHERE rut_hincha = ?", rut);
    }

    @Override
    public int contarActivasPorTipo(TipoCamiseta tipo) throws SQLException {
        return contar("SELECT COUNT(*) FROM camiseta WHERE tipo = ? AND estado <> 'Entregada'", tipo.name());
    }

    @Override
    public boolean existeIdentificador(String identificador) throws SQLException {
        return contar("SELECT COUNT(*) FROM camiseta WHERE identificador = ?", identificador) > 0;
    }

    private int contar(String sql, String parametro) throws SQLException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // ---------- INSERT ----------
    @Override
    public void insertar(Camiseta c) throws SQLException {
        String sql = "INSERT INTO camiseta (identificador, tipo, talla, anio, dorsal, rut_hincha, estado) "
                + "VALUES (?,?,?,?,?,?,?)";
        Connection cn = ConexionBD.getConexion();
        try {
            cn.setAutoCommit(false);
            guardarHincha(cn, c.getHincha());
            int id;
            try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, c.getIdentificador());
                ps.setString(2, c.getTipo().name());
                ps.setString(3, c.getTalla().name());
                ps.setInt(4, c.getAnio());
                ps.setInt(5, c.getDorsal());
                ps.setString(6, c.getHincha().getRut());
                ps.setString(7, c.getEstado().getTexto());
                verificarFilas(ps.executeUpdate(), "insertar la camiseta");
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se obtuvo el identificador generado de la camiseta.");
                    }
                    id = keys.getInt(1);
                }
            }
            insertarDetalle(cn, id, c);
            c.setId(id);
            cn.commit();
        } catch (SQLException e) {
            cn.rollback();
            throw e;
        } finally {
            ConexionBD.cerrar(cn);
        }
    }

    // ---------- UPDATE ----------
    @Override
    public void actualizar(Camiseta c) throws SQLException {
        String sql = "UPDATE camiseta SET talla=?, anio=?, dorsal=? WHERE id=?";
        Connection cn = ConexionBD.getConexion();
        try {
            cn.setAutoCommit(false);
            guardarHincha(cn, c.getHincha());
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, c.getTalla().name());
                ps.setInt(2, c.getAnio());
                ps.setInt(3, c.getDorsal());
                ps.setInt(4, c.getId());
                verificarFilas(ps.executeUpdate(), "actualizar la camiseta");
            }
            actualizarDetalle(cn, c);
            cn.commit();
        } catch (SQLException e) {
            cn.rollback();
            throw e;
        } finally {
            ConexionBD.cerrar(cn);
        }
    }

    @Override
    public void actualizarEstado(int id, EstadoPedido estado) throws SQLException {
        String sql = "UPDATE camiseta SET estado = ? WHERE id = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, estado.getTexto());
            ps.setInt(2, id);
            verificarFilas(ps.executeUpdate(), "cambiar el estado");
        }
    }

    // ---------- DELETE ----------
    @Override
    public void eliminar(int id) throws SQLException {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM camiseta WHERE id = ?")) {
            ps.setInt(1, id);
            verificarFilas(ps.executeUpdate(), "eliminar la camiseta");
        }
    }

    // ---------- utilidades ----------
    /** Inserta el cliente o actualiza nombre y teléfono si ya existe (misma transacción). */
    private void guardarHincha(Connection cn, Hincha h) throws SQLException {
        String sql = "INSERT INTO hincha (rut, nombre, telefono) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), telefono = VALUES(telefono)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, h.getRut());
            ps.setString(2, h.getNombre());
            ps.setString(3, h.getTelefono());
            ps.executeUpdate();
        }
    }

    private void verificarFilas(int filas, String operacion) throws SQLException {
        if (filas == 0) {
            throw new SQLException("No se afectó ninguna fila al " + operacion + ".");
        }
    }

    /** Inserta la fila de la tabla propia del subtipo (titular, alternativa o especial). */
    private void insertarDetalle(Connection cn, int id, Camiseta c) throws SQLException {
        if (c instanceof Titular t) {
            try (PreparedStatement ps = cn.prepareStatement(
                    "INSERT INTO titular (id_camiseta, parches, tipografia) VALUES (?,?,?)")) {
                ps.setInt(1, id);
                ps.setInt(2, t.getParches());
                ps.setString(3, t.getTipografia());
                verificarFilas(ps.executeUpdate(), "insertar los datos de la camiseta titular");
            }
        } else if (c instanceof Alternativa a) {
            try (PreparedStatement ps = cn.prepareStatement(
                    "INSERT INTO alternativa (id_camiseta, manga, nombre_dorsal) VALUES (?,?,?)")) {
                ps.setInt(1, id);
                ps.setString(2, a.getManga());
                ps.setString(3, a.getNombreDorsal());
                verificarFilas(ps.executeUpdate(), "insertar los datos de la camiseta alternativa");
            }
        } else if (c instanceof EdicionEspecial e) {
            try (PreparedStatement ps = cn.prepareStatement(
                    "INSERT INTO especial (id_camiseta, serie, caja) VALUES (?,?,?)")) {
                ps.setInt(1, id);
                ps.setInt(2, e.getSerie());
                ps.setString(3, e.getCaja());
                verificarFilas(ps.executeUpdate(), "insertar los datos de la edición especial");
            }
        }
    }

    /** Actualiza la fila de la tabla propia del subtipo. */
    private void actualizarDetalle(Connection cn, Camiseta c) throws SQLException {
        if (c instanceof Titular t) {
            try (PreparedStatement ps = cn.prepareStatement(
                    "UPDATE titular SET parches=?, tipografia=? WHERE id_camiseta=?")) {
                ps.setInt(1, t.getParches());
                ps.setString(2, t.getTipografia());
                ps.setInt(3, c.getId());
                verificarFilas(ps.executeUpdate(), "actualizar los datos de la camiseta titular");
            }
        } else if (c instanceof Alternativa a) {
            try (PreparedStatement ps = cn.prepareStatement(
                    "UPDATE alternativa SET manga=?, nombre_dorsal=? WHERE id_camiseta=?")) {
                ps.setString(1, a.getManga());
                ps.setString(2, a.getNombreDorsal());
                ps.setInt(3, c.getId());
                verificarFilas(ps.executeUpdate(), "actualizar los datos de la camiseta alternativa");
            }
        } else if (c instanceof EdicionEspecial e) {
            try (PreparedStatement ps = cn.prepareStatement(
                    "UPDATE especial SET serie=?, caja=? WHERE id_camiseta=?")) {
                ps.setInt(1, e.getSerie());
                ps.setString(2, e.getCaja());
                ps.setInt(3, c.getId());
                verificarFilas(ps.executeUpdate(), "actualizar los datos de la edición especial");
            }
        }
    }

    private Camiseta mapear(ResultSet rs, Hincha h) throws SQLException {
        TipoCamiseta tipo = TipoCamiseta.valueOf(rs.getString("tipo"));
        String ident = rs.getString("identificador");
        Talla talla = Talla.desde(rs.getString("talla"));
        int anio = rs.getInt("anio");
        int dorsal = rs.getInt("dorsal");


        Camiseta c = switch (tipo) {
            case TITULAR -> new Titular(ident, talla, anio, dorsal, h,
                    rs.getInt("parches"), rs.getString("tipografia"));
            case ALTERNATIVA -> new Alternativa(ident, talla, anio, dorsal, h,
                    rs.getString("manga"), rs.getString("nombre_dorsal"));
            case ESPECIAL -> new EdicionEspecial(ident, talla, anio, dorsal, h,
                    rs.getInt("serie"), rs.getString("caja"));
        };
        c.setId(rs.getInt("id"));
        c.setEstado(EstadoPedido.desdeTexto(rs.getString("estado")));
        return c;
    }
}
