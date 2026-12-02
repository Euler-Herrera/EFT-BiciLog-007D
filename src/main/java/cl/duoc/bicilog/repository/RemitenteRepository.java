package cl.duoc.bicilog.repository;

import cl.duoc.bicilog.dao.RemitenteDAO;
import cl.duoc.bicilog.dao.RemitenteDAOImpl;
import cl.duoc.bicilog.model.Remitente;

import java.sql.SQLException;
import java.util.List;

public class RemitenteRepository {
    private final RemitenteDAO remitenteDAO;

    public RemitenteRepository() {
        this.remitenteDAO = new RemitenteDAOImpl();
    }

    public List<Remitente> obtenerTodos() throws SQLException {
        return remitenteDAO.listarTodos();
    }

    public Remitente buscarPorId(int id) throws SQLException {
        return remitenteDAO.buscarPorId(id);
    }

    public boolean registrarRemitente(Remitente remitente) throws SQLException, IllegalArgumentException {
        if (remitente == null) {
            throw new IllegalArgumentException("El remitente no puede ser nulo.");
        }
        if (remitente.getCodigo() == null || remitente.getCodigo().trim().isEmpty()) {
            throw new IllegalArgumentException("El código del remitente es obligatorio.");
        }
        if (remitente.getNombre() == null || remitente.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del remitente es obligatorio.");
        }
        if (remitente.getCorreo() == null || !remitente.getCorreo().contains("@")) {
            throw new IllegalArgumentException("Debe ingresar un correo electrónico válido.");
        }

        Remitente existente = remitenteDAO.buscarPorCodigo(remitente.getCodigo().trim());
        if (existente != null) {
            throw new IllegalArgumentException("Ya existe un remitente con el código " + remitente.getCodigo() + ".");
        }

        remitente.setCodigo(remitente.getCodigo().trim().toUpperCase());
        remitente.setNombre(remitente.getNombre().trim());
        remitente.setCorreo(remitente.getCorreo().trim().toLowerCase());

        return remitenteDAO.insertar(remitente);
    }
}