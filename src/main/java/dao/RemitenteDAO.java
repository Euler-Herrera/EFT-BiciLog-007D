package dao;

import model.Remitente;

import java.util.List;
import java.util.Optional;

public interface RemitenteDAO {

    List<Remitente> listarTodos() throws PersistenciaException;

    Optional<Remitente> buscarPorCodigo(String codigo) throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;

    boolean insertar(Remitente remitente) throws PersistenciaException;
}