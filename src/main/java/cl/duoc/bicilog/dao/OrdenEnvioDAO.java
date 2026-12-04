package cl.duoc.bicilog.dao;

import cl.duoc.bicilog.model.OrdenEnvio;
import java.sql.SQLException;
import java.util.List;

public interface OrdenEnvioDAO {
    List<OrdenEnvio> listarTodas() throws SQLException;
    OrdenEnvio buscarPorCodigo(String codigo) throws SQLException;
    int contarPorRemitente(int remitenteId, Integer excluirOrdenId) throws SQLException;
    boolean insertar(OrdenEnvio orden) throws SQLException;
    boolean actualizar(OrdenEnvio orden) throws SQLException;
    boolean eliminar(int id) throws SQLException;
}