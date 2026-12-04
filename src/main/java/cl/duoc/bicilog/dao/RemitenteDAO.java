package cl.duoc.bicilog.dao;

import cl.duoc.bicilog.model.Remitente;
import java.sql.SQLException;
import java.util.List;

public interface RemitenteDAO {
    List<Remitente> listarTodos() throws SQLException;
    Remitente buscarPorId(int id) throws SQLException;
    Remitente buscarPorCodigo(String codigo) throws SQLException;
    boolean insertar(Remitente remitente) throws SQLException;
}
