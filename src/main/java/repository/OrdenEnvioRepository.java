package repository;
import dao.OrdenEnvioDAO;
import dao.PersistenciaException;
import dao.RemitenteDAO;
import model.OrdenEnvio;
import model.Remitente;
import model.ValidacionException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrdenEnvioRepository {

    public static final int MAX_SOLICITUDES_POR_REMITENTE = 5;

    private final OrdenEnvioDAO ordenEnvioDAO;
    private final RemitenteDAO remitenteDAO;

    public OrdenEnvioRepository(OrdenEnvioDAO ordenEnvioDAO, RemitenteDAO remitenteDAO) {
        if (ordenEnvioDAO == null || remitenteDAO == null) {
            throw new IllegalArgumentException("Los DAO inyectados al repositorio no pueden ser nulos.");
        }
        this.ordenEnvioDAO = ordenEnvioDAO;
        this.remitenteDAO = remitenteDAO;
    }

    public List<OrdenEnvio> obtenerTodasLasOrdenes() throws PersistenciaException {
        return ordenEnvioDAO.listarTodas();
    }

    public List<Remitente> obtenerTodosLosRemitentes() throws PersistenciaException {
        return remitenteDAO.listarTodos();
    }

    public Optional<OrdenEnvio> buscarPorCodigo(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.trim().isEmpty()) {
            return Optional.empty();
        }
        return ordenEnvioDAO.buscarPorCodigo(codigo.trim().toUpperCase());
    }

    // Sobrecarga 1: búsqueda por texto (código de solicitud o nombre de remitente)
    public List<OrdenEnvio> buscarSolicitudes(String criterio) throws PersistenciaException {
        List<OrdenEnvio> todas = ordenEnvioDAO.listarTodas();
        if (criterio == null || criterio.trim().isEmpty()) {
            return todas;
        }
        String filtro = criterio.trim().toLowerCase();
        List<OrdenEnvio> filtradas = new ArrayList<>();
        for (OrdenEnvio orden : todas) {
            boolean coincideCodigo = orden.getCodigo().toLowerCase().contains(filtro);
            boolean coincideRemitente = orden.getRemitente().getNombre().toLowerCase().contains(filtro);
            if (coincideCodigo || coincideRemitente) {
                filtradas.add(orden);
            }
        }
        return filtradas;
    }

    // Sobrecarga 2: búsqueda por entidad Remitente relacionada
    public List<OrdenEnvio> buscarSolicitudes(Remitente remitente) throws PersistenciaException {
        List<OrdenEnvio> todas = ordenEnvioDAO.listarTodas();
        if (remitente == null) {
            return todas;
        }
        List<OrdenEnvio> filtradas = new ArrayList<>();
        for (OrdenEnvio orden : todas) {
            if (orden.getRemitente().getCodigo().equals(remitente.getCodigo())) {
                filtradas.add(orden);
            }
        }
        return filtradas;
    }

    public int calcularTotalPolimorfico(List<OrdenEnvio> ordenes) {
        int total = 0;
        if (ordenes != null) {
            for (OrdenEnvio orden : ordenes) {
                total += orden.calcularValor();
            }
        }
        return total;
    }

    public void registrarOrden(OrdenEnvio orden) throws ValidacionException, PersistenciaException {
        if (orden == null) {
            throw new ValidacionException("La solicitud de envío no puede ser nula.");
        }
        if (ordenEnvioDAO.existeCodigo(orden.getCodigo())) {
            throw new ValidacionException("Ya existe una solicitud registrada con el código " + orden.getCodigo() + ".");
        }
        validarCupoRemitente(orden.getRemitente());

        if (!ordenEnvioDAO.insertar(orden)) {
            throw new PersistenciaException("No se pudo confirmar el registro de la solicitud en la base de datos.");
        }
    }

    public void registrarOrdenConNuevoRemitente(OrdenEnvio orden, Remitente nuevoRemitente)
            throws ValidacionException, PersistenciaException {
        if (orden == null || nuevoRemitente == null) {
            throw new ValidacionException("Debe completar los datos de la solicitud y del nuevo remitente.");
        }
        if (remitenteDAO.existeCodigo(nuevoRemitente.getCodigo())) {
            throw new ValidacionException("Ya existe un remitente con el código " + nuevoRemitente.getCodigo() + ".");
        }
        if (ordenEnvioDAO.existeCodigo(orden.getCodigo())) {
            throw new ValidacionException("Ya existe una solicitud registrada con el código " + orden.getCodigo() + ".");
        }

        if (!ordenEnvioDAO.insertarConNuevoRemitente(orden, nuevoRemitente)) {
            throw new PersistenciaException("No se pudo confirmar el registro del remitente y la solicitud.");
        }
    }

    public void actualizarOrden(OrdenEnvio ordenEditada, String codigoRemitenteOriginal)
            throws ValidacionException, PersistenciaException {
        if (ordenEditada == null) {
            throw new ValidacionException("La solicitud a actualizar no puede ser nula.");
        }
        String codigoRemitenteNuevo = ordenEditada.getRemitente().getCodigo();

        // Variante R2: solo verificar límite si cambia de remitente, sin contar dos veces la solicitud editada
        if (!codigoRemitenteNuevo.equals(codigoRemitenteOriginal)) {
            validarCupoRemitente(ordenEditada.getRemitente());
        }

        if (!ordenEnvioDAO.actualizar(ordenEditada)) {
            throw new PersistenciaException("No se pudo confirmar la actualización de la solicitud " + ordenEditada.getCodigo() + ".");
        }
    }

    public void eliminarOrden(String codigo) throws ValidacionException, PersistenciaException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new ValidacionException("Debe seleccionar una solicitud válida para eliminar.");
        }
        String codigoNormalizado = codigo.trim().toUpperCase();
        if (!ordenEnvioDAO.eliminar(codigoNormalizado)) {
            throw new PersistenciaException("No se encontró la solicitud " + codigoNormalizado + " o no pudo eliminarse.");
        }
    }

    private void validarCupoRemitente(Remitente remitente) throws ValidacionException, PersistenciaException {
        int cantidadActual = ordenEnvioDAO.contarPorRemitente(remitente.getCodigo());
        if (cantidadActual >= MAX_SOLICITUDES_POR_REMITENTE) {
            throw new ValidacionException(
                    "Regla R2: El remitente " + remitente.getNombre() + " (" + remitente.getCodigo() + ") " +
                            "ya tiene " + cantidadActual + " solicitudes registradas (máximo permitido: " +
                            MAX_SOLICITUDES_POR_REMITENTE + ")."
            );
        }
    }
}