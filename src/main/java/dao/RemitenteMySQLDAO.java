package dao;

import database.ConexionMySQL;
import model.Remitente;
import model.ValidacionException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RemitenteMySQLDAO implements RemitenteDAO {

    @Override
    public List<Remitente> listarTodos() throws PersistenciaException {
        String sql = "SELECT codigo, nombre, correo FROM remitente ORDER BY codigo ASC";
        List<Remitente> lista = new ArrayList<>();
        Connection con = null;

        try {
            con = ConexionMySQL.obtenerConexion();
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearRemitente(rs));
                }
            }
            return lista;
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al consultar los remitentes en MySQL: " + e.getMessage(), e);
        } finally {
            ConexionMySQL.cerrarConexion(con);
        }
    }

    @Override
    public Optional<Remitente> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT codigo, nombre, correo FROM remitente WHERE codigo = ?";
        Connection con = null;

        try {
            con = ConexionMySQL.obtenerConexion();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, codigo);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapearRemitente(rs));
                    }
                }
            }
            return Optional.empty();
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al buscar el remitente " + codigo + ": " + e.getMessage(), e);
        } finally {
            ConexionMySQL.cerrarConexion(con);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT 1 FROM remitente WHERE codigo = ?";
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
            throw new PersistenciaException("Error al verificar existencia del remitente: " + e.getMessage(), e);
        } finally {
            ConexionMySQL.cerrarConexion(con);
        }
    }

    @Override
    public boolean insertar(Remitente remitente) throws PersistenciaException {
        String sql = "INSERT INTO remitente (codigo, nombre, correo) VALUES (?, ?, ?)";
        Connection con = null;

        try {
            con = ConexionMySQL.obtenerConexion();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, remitente.getCodigo());
                ps.setString(2, remitente.getNombre());
                ps.setString(3, remitente.getCorreo());
                int filasAfectadas = ps.executeUpdate();
                return filasAfectadas > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el remitente en MySQL: " + e.getMessage(), e);
        } finally {
            ConexionMySQL.cerrarConexion(con);
        }
    }

    private Remitente mapearRemitente(ResultSet rs) throws SQLException, ValidacionException {
        return new Remitente(
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getString("correo")
        );
    }
}