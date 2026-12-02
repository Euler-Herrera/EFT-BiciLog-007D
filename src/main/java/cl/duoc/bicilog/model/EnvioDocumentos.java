package cl.duoc.bicilog.model;

public class EnvioDocumentos extends OrdenEnvio {
    private int kilometros;
    private String prioridad;

    public EnvioDocumentos() {
        super();
    }

    public EnvioDocumentos(int id, String codigo, String descripcion, int cantidadEnvios,
                           String estado, int remitenteId, Remitente remitente,
                           int kilometros, String prioridad) {
        super(id, codigo, descripcion, cantidadEnvios, estado, remitenteId, remitente);
        this.kilometros = kilometros;
        this.prioridad = prioridad;
    }

    @Override
    public String getTipoEnvio() {
        return "EnvioDocumentos";
    }

    @Override
    public int calcularValor() {
        int tarifaKm = "urgente".equalsIgnoreCase(prioridad) ? 150 : 50;
        return getCantidadEnvios() * kilometros * tarifaKm;
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " [Documentos] - " + getDescripcion()
                + " | Cant: " + getCantidadEnvios()
                + " | Dist: " + kilometros + " km (" + prioridad + ")"
                + " | Total: $" + calcularValor();
    }

    public int getKilometros() {
        return kilometros;
    }

    public void setKilometros(int kilometros) {
        this.kilometros = kilometros;
    }

    public String getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(String prioridad) {
        this.prioridad = prioridad;
    }
}