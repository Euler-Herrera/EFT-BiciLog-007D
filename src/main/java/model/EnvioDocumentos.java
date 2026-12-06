package model;

public class EnvioDocumentos extends OrdenEnvio implements Resumible {

    public static final String PRIORIDAD_NORMAL = "normal";
    public static final String PRIORIDAD_URGENTE = "urgente";

    private static final int TARIFA_NORMAL = 50;
    private static final int TARIFA_URGENTE = 150;

    private int kilometros;
    private String prioridad;

    public EnvioDocumentos(String codigo, String descripcion, int cantidadEnvios, Remitente remitente,
                           int kilometros, String prioridad) throws ValidacionException {
        super(codigo, descripcion, cantidadEnvios, remitente);
        setKilometros(kilometros);
        setPrioridad(prioridad);
    }

    public EnvioDocumentos(String codigo, String descripcion, int cantidadEnvios, String estado, Remitente remitente,
                           int kilometros, String prioridad) throws ValidacionException {
        super(codigo, descripcion, cantidadEnvios, estado, remitente);
        setKilometros(kilometros);
        setPrioridad(prioridad);
    }

    @Override
    public int calcularValor() {
        int tarifa = PRIORIDAD_URGENTE.equalsIgnoreCase(prioridad) ? TARIFA_URGENTE : TARIFA_NORMAL;
        return getCantidadEnvios() * kilometros * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return String.format(
                "[%s] Documentos: %s | %d envío(s), %d km, prioridad %s | Total: $%,d CLP",
                getCodigo(), getDescripcion(), getCantidadEnvios(), kilometros, prioridad, calcularValor()
        );
    }

    @Override
    public String getTipo() {
        return "EnvioDocumentos";
    }

    public int getKilometros() {
        return kilometros;
    }

    public final void setKilometros(int kilometros) throws ValidacionException {
        if (kilometros < 1 || kilometros > 500) {
            throw new ValidacionException("Los kilómetros para envío de documentos deben estar entre 1 y 500.");
        }
        this.kilometros = kilometros;
    }

    public String getPrioridad() {
        return prioridad;
    }

    public final void setPrioridad(String prioridad) throws ValidacionException {
        if (prioridad == null) {
            throw new ValidacionException("La prioridad del envío de documentos es obligatoria.");
        }
        String normalizada = prioridad.trim().toLowerCase();
        if (!PRIORIDAD_NORMAL.equals(normalizada) && !PRIORIDAD_URGENTE.equals(normalizada)) {
            throw new ValidacionException("Prioridad inválida. Debe ser 'normal' o 'urgente'.");
        }
        this.prioridad = normalizada;
    }
}