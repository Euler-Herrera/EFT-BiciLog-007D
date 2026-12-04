package cl.duoc.bicilog.repository;

import cl.duoc.bicilog.dao.OrdenEnvioDAO;
import cl.duoc.bicilog.dao.OrdenEnvioDAOImpl;
import cl.duoc.bicilog.model.EnvioDocumentos;
import cl.duoc.bicilog.model.EnvioPaquete;
import cl.duoc.bicilog.model.OrdenEnvio;

import java.sql.SQLException;
import java.util.List;

public class OrdenEnvioRepository {
    private static final int MAX_ORDENES_POR_REMITENTE = 5;
    private static final String REGEX_CODIGO_ENVIO = "^ENV-\\d{4}$";
    private final OrdenEnvioDAO ordenEnvioDAO;

    public OrdenEnvioRepository() {
        this.ordenEnvioDAO = new OrdenEnvioDAOImpl();
    }

    public List<OrdenEnvio> obtenerTodas() throws SQLException {
        return ordenEnvioDAO.listarTodas();
    }

    public boolean registrarOrden(OrdenEnvio orden) throws SQLException, IllegalArgumentException {
        validarDatosOrden(orden, true);

        int cantidadActual = ordenEnvioDAO.contarPorRemitente(orden.getRemitenteId(), null);
        if (cantidadActual >= MAX_ORDENES_POR_REMITENTE) {
            throw new IllegalArgumentException(
                    "Regla R2: El remitente seleccionado ya alcanzó el máximo de "
                            + MAX_ORDENES_POR_REMITENTE + " órdenes de envío registradas."
            );
        }

        return ordenEnvioDAO.insertar(orden);
    }

    public boolean actualizarOrden(OrdenEnvio orden) throws SQLException, IllegalArgumentException {
        if (orden == null || orden.getId() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una orden válida para editar.");
        }
        validarDatosOrden(orden, false);

        int cantidadActual = ordenEnvioDAO.contarPorRemitente(orden.getRemitenteId(), orden.getId());
        if (cantidadActual >= MAX_ORDENES_POR_REMITENTE) {
            throw new IllegalArgumentException(
                    "Regla R2: El remitente seleccionado ya alcanzó el máximo de "
                            + MAX_ORDENES_POR_REMITENTE + " órdenes de envío registradas."
            );
        }

        return ordenEnvioDAO.actualizar(orden);
    }

    public boolean eliminarOrden(int id) throws SQLException, IllegalArgumentException {
        if (id <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una orden válida para eliminar.");
        }
        return ordenEnvioDAO.eliminar(id);
    }

    private void validarDatosOrden(OrdenEnvio orden, boolean esNueva) throws SQLException, IllegalArgumentException {
        if (orden == null) {
            throw new IllegalArgumentException("La orden de envío no puede ser nula.");
        }
        if (orden.getCodigo() == null || orden.getCodigo().trim().isEmpty()) {
            throw new IllegalArgumentException("El código de la orden es obligatorio (ej: ENV-0001).");
        }

        orden.setCodigo(orden.getCodigo().trim().toUpperCase());
        if (!orden.getCodigo().matches(REGEX_CODIGO_ENVIO)) {
            throw new IllegalArgumentException("El código debe tener el formato ENV- seguido de 4 dígitos (ej: ENV-0001).");
        }

        if (orden.getDescripcion() == null || orden.getDescripcion().trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción de la orden es obligatoria.");
        }
        orden.setDescripcion(orden.getDescripcion().trim());

        if (orden.getCantidadEnvios() < 1 || orden.getCantidadEnvios() > 100) {
            throw new IllegalArgumentException("La cantidad de envíos debe estar entre 1 y 100.");
        }
        if (orden.getRemitenteId() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un remitente válido.");
        }
        if (orden.getEstado() == null ||
                (!orden.getEstado().equals("Pendiente") &&
                        !orden.getEstado().equals("En proceso") &&
                        !orden.getEstado().equals("Finalizada"))) {
            throw new IllegalArgumentException("El estado debe ser Pendiente, En proceso o Finalizada.");
        }

        if (esNueva) {
            OrdenEnvio existente = ordenEnvioDAO.buscarPorCodigo(orden.getCodigo());
            if (existente != null) {
                throw new IllegalArgumentException("Ya existe una orden con el código " + orden.getCodigo() + ".");
            }
        }

        if (orden instanceof EnvioDocumentos doc) {
            if (doc.getKilometros() < 1 || doc.getKilometros() > 500) {
                throw new IllegalArgumentException("Los kilómetros deben estar entre 1 y 500.");
            }
            if (doc.getPrioridad() == null ||
                    (!doc.getPrioridad().equalsIgnoreCase("normal") &&
                            !doc.getPrioridad().equalsIgnoreCase("urgente"))) {
                throw new IllegalArgumentException("La prioridad debe ser 'normal' o 'urgente'.");
            }
            doc.setPrioridad(doc.getPrioridad().toLowerCase());
        } else if (orden instanceof EnvioPaquete paq) {
            if (paq.getTamano() == null ||
                    (!paq.getTamano().equalsIgnoreCase("pequeño") &&
                            !paq.getTamano().equalsIgnoreCase("mediano"))) {
                throw new IllegalArgumentException("El tamaño debe ser 'pequeño' o 'mediano'.");
            }
            if (paq.getProteccion() == null ||
                    (!paq.getProteccion().equalsIgnoreCase("simple") &&
                            !paq.getProteccion().equalsIgnoreCase("reforzada"))) {
                throw new IllegalArgumentException("La protección debe ser 'simple' o 'reforzada'.");
            }
            paq.setTamano(paq.getTamano().toLowerCase());
            paq.setProteccion(paq.getProteccion().toLowerCase());
        }
    }
}