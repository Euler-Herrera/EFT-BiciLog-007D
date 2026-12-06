package dao;

import model.OrdenEnvio;
import model.Remitente;

import java.util.List;
import java.util.Optional;

public interface OrdenEnvioDAO {

    List<OrdenEnvio> ListarTodas() throws PersistenciaExcepcion;

    Optional<OrdenEnvio> buscarPorCodigo(String codigo) throws PersistenciaExcepcion;

    boolean existeCodigo(String codigo) throws PersistenciaExcepcion;

    int contarPorRemitente(String remitenteCodigo)throws PersistenciaExcepcion;

    boolean insertar(OrdenEnvio orden) throws  PersistenciaExcepcion;

    boolean insetarConNuevoRemitente(OrdenEnvio orden,Remitente nuevoRemitente) throws PersistenciaExcepcion;

    boolean actualizar(OrdenEnvio orden) throws PersistenciaExcepcion;

    boolean eliminar(String codigo) throws PersistenciaExcepcion;
}
