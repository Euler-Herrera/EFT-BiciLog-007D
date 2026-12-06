package dao;

import model.Remitente;

import java.util.List;
import java.util.Optional;

public interface RemitenteDAO {

    List<Remitente> ListarTodos() throws PersistenciaExcepcion;
    Optional<Remitente> buscarPorCodigo(String codigo) throws PersistenciaExcepcion;
    boolean existeCodigo(String codigo) throws PersistenciaExcepcion;
    boolean insertar(Remitente remitente) throws PersistenciaExcepcion;
}
