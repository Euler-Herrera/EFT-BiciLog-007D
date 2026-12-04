package cl.duoc.bicilog.repository;

import cl.duoc.bicilog.dao.RemitenteDAO;
import cl.duoc.bicilog.dao.RemitenteDAOImpl;
import cl.duoc.bicilog.model.Remitente;

import java.sql.SQLException;
import java.util.List;

public class RemitenteRepository {
    private static final String REGEX_CODIGO_REMITENTE = "^ENT-\\d{4}$";
    private static final String REGEX_CORREO = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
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
            throw new IllegalArgumentException("El código del remitente es obligatorio (ej: ENT-0001).");
        }

        String codigoNormalizado = remitente.getCodigo().trim().toUpperCase();
        if (!codigoNormalizado.matches(REGEX_CODIGO_REMITENTE)) {
            throw new IllegalArgumentException("El código del remitente debe tener el formato ENT- seguido de 4 dígitos (ej: ENT-0001).");
        }

        if (remitente.getNombre() == null || remitente.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del remitente es obligatorio.");
        }

        String correoNormalizado = remitente.getCorreo() == null ? "" : remitente.getCorreo().trim().toLowerCase();
        if (!correoNormalizado.matches(REGEX_CORREO)) {
            throw new IllegalArgumentException("Debe ingresar un correo electrónico válido (ej: contacto@empresa.cl).");
        }

        Remitente existente = remitenteDAO.buscarPorCodigo(codigoNormalizado);
        if (existente != null) {
            throw new IllegalArgumentException("Ya existe un remitente con el código " + codigoNormalizado + ".");
        }

        remitente.setCodigo(codigoNormalizado);
        remitente.setNombre(remitente.getNombre().trim());
        remitente.setCorreo(correoNormalizado);

        return remitenteDAO.insertar(remitente);
    }
}