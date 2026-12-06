package model;

public class EnvioPaquete extends OrdenEnvio implements Resumible {

    public static final String TAMANO_PEQUENO = "pequeño";
    public static final String TAMANO_MEDIANO = "mediano";

    public static final String PROTECCION_SIMPLE = "simple";
    public static final String PROTECCION_REFORZADA = "reforzada";

    private static final int TARIFA_PEQUENO = 2000;
    private static final int TARIFA_MEDIANO = 3500;
    private static final int RECARGO_SIMPLE = 0;
    private static final int RECARGO_REFORZADA = 500;

    private String tamano;
    private String proteccion;

    public EnvioPaquete(String codigo, String descripcion, int cantidadEnvios, Remitente remitente,
                        String tamano, String proteccion) throws ValidacionException {
        super(codigo, descripcion, cantidadEnvios, remitente);
        setTamano(tamano);
        setProteccion(proteccion);
    }

    public EnvioPaquete(String codigo, String descripcion, int cantidadEnvios, String estado, Remitente remitente,
                        String tamano, String proteccion) throws ValidacionException {
        super(codigo, descripcion, cantidadEnvios, estado, remitente);
        setTamano(tamano);
        setProteccion(proteccion);
    }

    @Override
    public int calcularValor() {
        int tarifaTamano = TAMANO_MEDIANO.equalsIgnoreCase(tamano) ? TARIFA_MEDIANO : TARIFA_PEQUENO;
        int recargoProteccion = PROTECCION_REFORZADA.equalsIgnoreCase(proteccion) ? RECARGO_REFORZADA : RECARGO_SIMPLE;
        return getCantidadEnvios() * (tarifaTamano + recargoProteccion);
    }

    @Override
    public String obtenerResumen() {
        return String.format(
                "[%s] Paquete: %s | %d envío(s), tamaño %s, protección %s | Total: $%,d CLP",
                getCodigo(), getDescripcion(), getCantidadEnvios(), tamano, proteccion, calcularValor()
        );
    }

    @Override
    public String getTipo() {
        return "EnvioPaquete";
    }

    public String getTamano() {
        return tamano;
    }

    public final void setTamano(String tamano) throws ValidacionException {
        if (tamano == null) {
            throw new ValidacionException("El tamaño del paquete es obligatorio.");
        }
        String normalizado = tamano.trim().toLowerCase();
        if (!TAMANO_PEQUENO.equals(normalizado) && !TAMANO_MEDIANO.equals(normalizado)) {
            throw new ValidacionException("Tamaño inválido. Debe ser 'pequeño' o 'mediano'.");
        }
        this.tamano = normalizado;
    }

    public String getProteccion() {
        return proteccion;
    }

    public final void setProteccion(String proteccion) throws ValidacionException {
        if (proteccion == null) {
            throw new ValidacionException("El tipo de protección del paquete es obligatorio.");
        }
        String normalizada = proteccion.trim().toLowerCase();
        if (!PROTECCION_SIMPLE.equals(normalizada) && !PROTECCION_REFORZADA.equals(normalizada)) {
            throw new ValidacionException("Protección inválida. Debe ser 'simple' o 'reforzada'.");
        }
        this.proteccion = normalizada;
    }
}