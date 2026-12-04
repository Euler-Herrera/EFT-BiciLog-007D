package cl.duoc.bicilog.dao;

import cl.duoc.bicilog.model.EnvioDocumentos;
import cl.duoc.bicilog.model.EnvioPaquete;
import cl.duoc.bicilog.model.OrdenEnvio;
import cl.duoc.bicilog.model.Remitente;
import cl.duoc.bicilog.util.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class OrdenEnvioDAOImpl implements OrdenEnvioDAO {

    private static final String SELECT_BASE =
            "SELECT o.id, o.codigo, o.tipo_envio, o.descripcion, o.cantidad_envios, o.estado, " +
                    "o.remitente_id, o.kilometros, o.prioridad, o.tamano, o.proteccion, " +
                    "r.codigo AS rem_codigo, r.nombre AS rem_nombre, r.correo AS rem_correo " +
                    "FROM orden_envio o " +
                    "INNER JOIN remitente r ON o.remitente_id = r.id ";

    @Override
    public List<OrdenEnvio> listarTodas() throws SQLException {
        List<OrdenEnvio> lista = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY o.id ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = ConexionDB.obtenerConexion();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearOrden(rs));
            }
        } finally {
            ConexionDB.cerrarRecursos(conn, ps, rs);
        }
        return lista;
    }

    @Override
    public OrdenEnvio buscarPorCodigo(String codigo) throws SQLException {
        String sql = SELECT_BASE + "WHERE o.codigo = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = ConexionDB.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, codigo);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapearOrden(rs);
            }
        } finally {
            ConexionDB.cerrarRecursos(conn, ps, rs);
        }
        return null;
    }

    @Override
    public int contarPorRemitente(int remitenteId, Integer excluirOrdenId) throws SQLException {
        String sql = (excluirOrdenId == null)
                ? "SELECT COUNT(*) FROM orden_envio WHERE remitente_id = ?"
                : "SELECT COUNT(*) FROM orden_envio WHERE remitente_id = ? AND id <> ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = ConexionDB.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, remitenteId);
            if (excluirOrdenId != null) {
                ps.setInt(2, excluirOrdenId);
            }
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } finally {
            ConexionDB.cerrarRecursos(conn, ps, rs);
        }
        return 0;
    }

    @Override
    public boolean insertar(OrdenEnvio orden) throws SQLException {
        String sql = "INSERT INTO orden_envio (codigo, tipo_envio, descripcion, cantidad_envios, estado, " +
                "remitente_id, kilometros, prioridad, tamano, proteccion) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = ConexionDB.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, orden.getCodigo());
            ps.setString(2, orden.getTipoEnvio());
            ps.setString(3, orden.getDescripcion());
            ps.setInt(4, orden.getCantidadEnvios());
            ps.setString(5, orden.getEstado());
            ps.setInt(6, orden.getRemitenteId());
            setParametrosSubtipo(ps, orden, 7);

            return ps.executeUpdate() > 0;
        } finally {
            ConexionDB.cerrarRecursos(conn, ps);
        }
    }

    @Override
    public boolean actualizar(OrdenEnvio orden) throws SQLException {
        String sql = "UPDATE orden_envio SET tipo_envio = ?, descripcion = ?, cantidad_envios = ?, " +
                "estado = ?, remitente_id = ?, kilometros = ?, prioridad = ?, tamano = ?, proteccion = ? " +
                "WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = ConexionDB.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, orden.getTipoEnvio());
            ps.setString(2, orden.getDescripcion());
            ps.setInt(3, orden.getCantidadEnvios());
            ps.setString(4, orden.getEstado());
            ps.setInt(5, orden.getRemitenteId());
            setParametrosSubtipo(ps, orden, 6);
            ps.setInt(10, orden.getId());

            return ps.executeUpdate() > 0;
        } finally {
            ConexionDB.cerrarRecursos(conn, ps);
        }
    }

    @Override
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM orden_envio WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = ConexionDB.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        } finally {
            ConexionDB.cerrarRecursos(conn, ps);
        }
    }

    private void setParametrosSubtipo(PreparedStatement ps, OrdenEnvio orden, int indiceInicio) throws SQLException {
        if (orden instanceof EnvioDocumentos doc) {
            ps.setInt(indiceInicio, doc.getKilometros());
            ps.setString(indiceInicio + 1, doc.getPrioridad());
            ps.setNull(indiceInicio + 2, Types.VARCHAR);
            ps.setNull(indiceInicio + 3, Types.VARCHAR);
        } else if (orden instanceof EnvioPaquete paq) {
            ps.setNull(indiceInicio, Types.INTEGER);
            ps.setNull(indiceInicio + 1, Types.VARCHAR);
            ps.setString(indiceInicio + 2, paq.getTamano());
            ps.setString(indiceInicio + 3, paq.getProteccion());
        }
    }

    private OrdenEnvio mapearOrden(ResultSet rs) throws SQLException {
        Remitente remitente = new Remitente(
                rs.getInt("remitente_id"),
                rs.getString("rem_codigo"),
                rs.getString("rem_nombre"),
                rs.getString("rem_correo")
        );

        int id = rs.getInt("id");
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo_envio");
        String descripcion = rs.getString("descripcion");
        int cantidad = rs.getInt("cantidad_envios");
        String estado = rs.getString("estado");
        int remitenteId = rs.getInt("remitente_id");

        if ("EnvioDocumentos".equalsIgnoreCase(tipo)) {
            return new EnvioDocumentos(
                    id, codigo, descripcion, cantidad, estado, remitenteId, remitente,
                    rs.getInt("kilometros"),
                    rs.getString("prioridad")
            );
        } else {
            return new EnvioPaquete(
                    id, codigo, descripcion, cantidad, estado, remitenteId, remitente,
                    rs.getString("tamano"),
                    rs.getString("proteccion")
            );
        }
    }
}
