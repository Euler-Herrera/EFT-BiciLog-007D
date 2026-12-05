package dao;

import database.ConexionMySQL;
import model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrdenEnvioMySQLDAO implements OrdenEnvioDAO {

    private static final String SQL_SELECT_BASE =
            "SELECT o.codigo, o.tipo, o.descripcion, o.cantidad_envios, o.estado, " +
                    "       r.codigo AS rem_codigo, r.nombre AS rem_nombre, r.correo AS rem_correo, " +
                    "       d.kilometros, d.prioridad, " +
                    "       p.tamano, p.proteccion " +
                    "FROM orden_envio o " +
                    "INNER JOIN remitente r ON o.remitente_codigo = r.codigo " +
                    "LEFT JOIN envio_documentos d ON o.codigo = d.orden_codigo " +
                    "LEFT JOIN envio_paquete p ON o.codigo = p.orden_codigo ";

    @Override
    public List<OrdenEnvio> listarTodas() throws PersistenciaException {
        String sql = SQL_SELECT_BASE + "ORDER BY o.codigo ASC";
        List<OrdenEnvio> ordenes = new ArrayList<>();
        Connection con = null;

        try {
            con = ConexionMySQL.obtenerConexion();
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ordenes.add(mapearOrden(rs));
                }
            }
            return ordenes;
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("No se pudieron cargar las solicitudes desde MySQL: " + e.getMessage(), e);
        } finally {
            ConexionMySQL.cerrarConexion(con);
        }
    }

    @Override
    public Optional<OrdenEnvio> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = SQL_SELECT_BASE + "WHERE o.codigo = ?";
        Connection con = null;

        try {
            con = ConexionMySQL.obtenerConexion();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, codigo);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapearOrden(rs));
                    }
                }
            }
            return Optional.empty();
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al buscar la solicitud " + codigo + ": " + e.getMessage(), e);
        } finally {
            ConexionMySQL.cerrarConexion(con);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT 1 FROM orden_envio WHERE codigo = ?";
        Connection con = null;

        try {
            con = ConexionMySQL.obtenerConexion();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, codigo);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar duplicidad de código: " + e.getMessage(), e);
        } finally {
            ConexionMySQL.cerrarConexion(con);
        }
    }

    @Override
    public int contarPorRemitente(String remitenteCodigo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) AS total FROM orden_envio WHERE remitente_codigo = ?";
        Connection con = null;

        try {
            con = ConexionMySQL.obtenerConexion();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, remitenteCodigo);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("total");
                    }
                }
            }
            return 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar las solicitudes del remitente: " + e.getMessage(), e);
        } finally {
            ConexionMySQL.cerrarConexion(con);
        }
    }

    @Override
    public boolean insertar(OrdenEnvio orden) throws PersistenciaException {
        Connection con = null;

        try {
            con = ConexionMySQL.obtenerConexion();
            con.setAutoCommit(false);

            insertarOrdenYSubtipo(con, orden);

            con.commit();
            return true;
        } catch (SQLException e) {
            revertirTransaccion(con);
            throw new PersistenciaException("Error al guardar la solicitud en MySQL: " + e.getMessage(), e);
        } finally {
            restaurarYCerrar(con);
        }
    }

    @Override
    public boolean insertarConNuevoRemitente(OrdenEnvio orden, Remitente nuevoRemitente) throws PersistenciaException {
        String sqlRemitente = "INSERT INTO remitente (codigo, nombre, correo) VALUES (?, ?, ?)";
        Connection con = null;

        try {
            con = ConexionMySQL.obtenerConexion();
            con.setAutoCommit(false);

            try (PreparedStatement psRem = con.prepareStatement(sqlRemitente)) {
                psRem.setString(1, nuevoRemitente.getCodigo());
                psRem.setString(2, nuevoRemitente.getNombre());
                psRem.setString(3, nuevoRemitente.getCorreo());
                if (psRem.executeUpdate() == 0) {
                    throw new SQLException("No se insertó ninguna fila en la tabla remitente.");
                }
            }

            insertarOrdenYSubtipo(con, orden);

            con.commit();
            return true;
        } catch (SQLException e) {
            revertirTransaccion(con);
            throw new PersistenciaException("Error al registrar el remitente y su solicitud: " + e.getMessage(), e);
        } finally {
            restaurarYCerrar(con);
        }
    }

    @Override
    public boolean actualizar(OrdenEnvio orden) throws PersistenciaException {
        String sqlUpdateOrden =
                "UPDATE orden_envio SET tipo = ?, descripcion = ?, cantidad_envios = ?, estado = ?, remitente_codigo = ? " +
                        "WHERE codigo = ?";
        String sqlDelDoc = "DELETE FROM envio_documentos WHERE orden_codigo = ?";
        String sqlDelPaq = "DELETE FROM envio_paquete WHERE orden_codigo = ?";
        Connection con = null;

        try {
            con = ConexionMySQL.obtenerConexion();
            con.setAutoCommit(false);

            try (PreparedStatement psOrden = con.prepareStatement(sqlUpdateOrden)) {
                psOrden.setString(1, orden.getTipo());
                psOrden.setString(2, orden.getDescripcion());
                psOrden.setInt(3, orden.getCantidadEnvios());
                psOrden.setString(4, orden.getEstado());
                psOrden.setString(5, orden.getRemitente().getCodigo());
                psOrden.setString(6, orden.getCodigo());
                if (psOrden.executeUpdate() == 0) {
                    throw new SQLException("No se encontró la solicitud " + orden.getCodigo() + " para actualizar.");
                }
            }

            try (PreparedStatement psDelDoc = con.prepareStatement(sqlDelDoc);
                 PreparedStatement psDelPaq = con.prepareStatement(sqlDelPaq)) {
                psDelDoc.setString(1, orden.getCodigo());
                psDelDoc.executeUpdate();
                psDelPaq.setString(1, orden.getCodigo());
                psDelPaq.executeUpdate();
            }

            insertarDetalleSubtipo(con, orden);

            con.commit();
            return true;
        } catch (SQLException e) {
            revertirTransaccion(con);
            throw new PersistenciaException("Error al actualizar la solicitud en MySQL: " + e.getMessage(), e);
        } finally {
            restaurarYCerrar(con);
        }
    }

    @Override
    public boolean eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM orden_envio WHERE codigo = ?";
        Connection con = null;

        try {
            con = ConexionMySQL.obtenerConexion();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, codigo);
                int filasAfectadas = ps.executeUpdate();
                return filasAfectadas > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la solicitud " + codigo + ": " + e.getMessage(), e);
        } finally {
            ConexionMySQL.cerrarConexion(con);
        }
    }

    private void insertarOrdenYSubtipo(Connection con, OrdenEnvio orden) throws SQLException {
        String sqlOrden =
                "INSERT INTO orden_envio (codigo, tipo, descripcion, cantidad_envios, estado, remitente_codigo) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement psOrden = con.prepareStatement(sqlOrden)) {
            psOrden.setString(1, orden.getCodigo());
            psOrden.setString(2, orden.getTipo());
            psOrden.setString(3, orden.getDescripcion());
            psOrden.setInt(4, orden.getCantidadEnvios());
            psOrden.setString(5, orden.getEstado());
            psOrden.setString(6, orden.getRemitente().getCodigo());
            if (psOrden.executeUpdate() == 0) {
                throw new SQLException("No se insertó ninguna fila en orden_envio.");
            }
        }

        insertarDetalleSubtipo(con, orden);
    }

    private void insertarDetalleSubtipo(Connection con, OrdenEnvio orden) throws SQLException {
        if (orden instanceof EnvioDocumentos doc) {
            String sqlDoc = "INSERT INTO envio_documentos (orden_codigo, kilometros, prioridad) VALUES (?, ?, ?)";
            try (PreparedStatement psDoc = con.prepareStatement(sqlDoc)) {
                psDoc.setString(1, doc.getCodigo());
                psDoc.setInt(2, doc.getKilometros());
                psDoc.setString(3, doc.getPrioridad());
                if (psDoc.executeUpdate() == 0) {
                    throw new SQLException("No se insertó el detalle en envio_documentos.");
                }
            }
        } else if (orden instanceof EnvioPaquete paq) {
            String sqlPaq = "INSERT INTO envio_paquete (orden_codigo, tamano, proteccion) VALUES (?, ?, ?)";
            try (PreparedStatement psPaq = con.prepareStatement(sqlPaq)) {
                psPaq.setString(1, paq.getCodigo());
                psPaq.setString(2, paq.getTamano());
                psPaq.setString(3, paq.getProteccion());
                if (psPaq.executeUpdate() == 0) {
                    throw new SQLException("No se insertó el detalle en envio_paquete.");
                }
            }
        } else {
            throw new SQLException("Subtipo de orden no soportado: " + orden.getClass().getName());
        }
    }

    private OrdenEnvio mapearOrden(ResultSet rs) throws SQLException, ValidacionException {
        Remitente remitente = new Remitente(
                rs.getString("rem_codigo"),
                rs.getString("rem_nombre"),
                rs.getString("rem_correo")
        );

        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        String descripcion = rs.getString("descripcion");
        int cantidadEnvios = rs.getInt("cantidad_envios");
        String estado = rs.getString("estado");

        if ("EnvioDocumentos".equals(tipo)) {
            int kilometros = rs.getInt("kilometros");
            String prioridad = rs.getString("prioridad");
            return new EnvioDocumentos(codigo, descripcion, cantidadEnvios, estado, remitente, kilometros, prioridad);
        } else if ("EnvioPaquete".equals(tipo)) {
            String tamano = rs.getString("tamano");
            String proteccion = rs.getString("proteccion");
            return new EnvioPaquete(codigo, descripcion, cantidadEnvios, estado, remitente, tamano, proteccion);
        }
        throw new ValidacionException("Tipo de orden desconocido en base de datos: " + tipo);
    }

    private void revertirTransaccion(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException ex) {
                System.err.println("Error al revertir transacción: " + ex.getMessage());
            }
        }
    }

    private void restaurarYCerrar(Connection con) {
        if (con != null) {
            try {
                con.setAutoCommit(true);
            } catch (SQLException ex) {
                System.err.println("Error al restaurar autoCommit: " + ex.getMessage());
            }
            ConexionMySQL.cerrarConexion(con);
        }
    }
}
