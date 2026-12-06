package dao;

import model.OrdenEnvio;
import model.Remitente;

import java.util.List;
import java.util.Optional;

public interface OrdenEnvioDAO {

    List<OrdenEnvio> listarTodas() throws PersistenciaException;

    Optional<OrdenEnvio> buscarPorCodigo(String codigo) throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;

    int contarPorRemitente(String remitenteCodigo) throws PersistenciaException;

    boolean insertar(OrdenEnvio orden) throws PersistenciaException;

    boolean insertarConNuevoRemitente(OrdenEnvio orden, Remitente nuevoRemitente) throws PersistenciaException;

    boolean actualizar(OrdenEnvio orden) throws PersistenciaException;

    boolean eliminar(String codigo) throws PersistenciaException;
}