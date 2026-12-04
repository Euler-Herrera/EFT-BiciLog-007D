package cl.duoc.bicilog.dao;

import cl.duoc.bicilog.model.Remitente;
import cl.duoc.bicilog.util.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class RemitenteDAOImpl implements RemitenteDAO {

    @Override
    public List<Remitente> listarTodos() throws SQLException {
        List<Remitente> lista = new ArrayList<>();
        String sql = "SELECT id, codigo, nombre, correo FROM remitente ORDER BY nombre ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = ConexionDB.obtenerConexion();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearRemitente(rs));
            }
        } finally {
            ConexionDB.cerrarRecursos(conn, ps, rs);
        }
        return lista;
    }

    @Override
    public Remitente buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, codigo, nombre, correo FROM remitente WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = ConexionDB.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapearRemitente(rs);
            }
        } finally {
            ConexionDB.cerrarRecursos(conn, ps, rs);
        }
        return null;
    }

    @Override
    public Remitente buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT id, codigo, nombre, correo FROM remitente WHERE codigo = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = ConexionDB.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, codigo);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapearRemitente(rs);
            }
        } finally {
            ConexionDB.cerrarRecursos(conn, ps, rs);
        }
        return null;
    }

    @Override
    public boolean insertar(Remitente remitente) throws SQLException {
        String sql = "INSERT INTO remitente (codigo, nombre, correo) VALUES (?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = ConexionDB.obtenerConexion();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, remitente.getCodigo());
            ps.setString(2, remitente.getNombre());
            ps.setString(3, remitente.getCorreo());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    remitente.setId(rs.getInt(1));
                }
                return true;
            }
            return false;
        } finally {
            ConexionDB.cerrarRecursos(conn, ps, rs);
        }
    }

    private Remitente mapearRemitente(ResultSet rs) throws SQLException {
        return new Remitente(
                rs.getInt("id"),
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getString("correo")
        );
    }
}
