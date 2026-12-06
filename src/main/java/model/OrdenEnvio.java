package model;

import java.util.Objects;

public abstract class OrdenEnvio {

    public static final String ESTADO_PENDIENTE = "Pendiente";
    public static final String ESTADO_EN_PROCESO = "En proceso";
    public static final String ESTADO_FINALIZADA = "Finalizada";

    private static final String REGEX_CODIGO = "^ENV-\\d{4}$";

    private final String codigo;
    private String descripcion;
    private int cantidadEnvios;
    private String estado;
    private Remitente remitente;

    protected OrdenEnvio(String codigo, String descripcion, int cantidadEnvios, Remitente remitente)
            throws ValidacionException {
        this(codigo, descripcion, cantidadEnvios, ESTADO_PENDIENTE, remitente);
    }

    protected OrdenEnvio(String codigo, String descripcion, int cantidadEnvios, String estado, Remitente remitente)
            throws ValidacionException {
        if (codigo == null || !codigo.trim().matches(REGEX_CODIGO)) {
            throw new ValidacionException("El código de la solicitud debe tener el formato ENV-0000 (ej. ENV-0001).");
        }
        this.codigo = codigo.trim();
        setDescripcion(descripcion);
        setCantidadEnvios(cantidadEnvios);
        setEstado(estado);
        setRemitente(remitente);
    }

    public abstract int calcularValor();

    public abstract String getTipo();

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public final void setDescripcion(String descripcion) throws ValidacionException {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new ValidacionException("La descripción de la solicitud es obligatoria.");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidadEnvios() {
        return cantidadEnvios;
    }

    public final void setCantidadEnvios(int cantidadEnvios) throws ValidacionException {
        if (cantidadEnvios < 1 || cantidadEnvios > 100) {
            throw new ValidacionException("La cantidad de envíos debe estar entre 1 y 100.");
        }
        this.cantidadEnvios = cantidadEnvios;
    }

    public String getEstado() {
        return estado;
    }

    public final void setEstado(String estado) throws ValidacionException {
        if (estado == null) {
            throw new ValidacionException("El estado de la solicitud no puede ser nulo.");
        }
        String normalizado = estado.trim();
        if (!ESTADO_PENDIENTE.equals(normalizado)
                && !ESTADO_EN_PROCESO.equals(normalizado)
                && !ESTADO_FINALIZADA.equals(normalizado)) {
            throw new ValidacionException("Estado inválido. Valores permitidos: Pendiente, En proceso o Finalizada.");
        }
        this.estado = normalizado;
    }

    public Remitente getRemitente() {
        return remitente;
    }

    public final void setRemitente(Remitente remitente) throws ValidacionException {
        if (remitente == null) {
            throw new ValidacionException("Toda solicitud debe estar asociada a un remitente válido.");
        }
        this.remitente = remitente;
    }

    public String getNombreRemitente() {
        return remitente != null ? remitente.getNombre() : "";
    }

    public int getValorCalculado() {
        return calcularValor();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrdenEnvio that)) return false;
        return Objects.equals(codigo, that.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}