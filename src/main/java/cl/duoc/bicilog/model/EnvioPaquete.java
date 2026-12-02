package cl.duoc.bicilog.model;

public class EnvioPaquete extends OrdenEnvio {
    private String tamano;
    private String proteccion;

    public EnvioPaquete() {
        super();
    }

    public EnvioPaquete(int id, String codigo, String descripcion, int cantidadEnvios,
                        String estado, int remitenteId, Remitente remitente,
                        String tamano, String proteccion) {
        super(id, codigo, descripcion, cantidadEnvios, estado, remitenteId, remitente);
        this.tamano = tamano;
        this.proteccion = proteccion;
    }

    @Override
    public String getTipoEnvio() {
        return "EnvioPaquete";
    }

    @Override
    public int calcularValor() {
        int tarifaBase = "mediano".equalsIgnoreCase(tamano) ? 3500 : 2000;
        int extraProteccion = "reforzada".equalsIgnoreCase(proteccion) ? 1000 : 0;
        return getCantidadEnvios() * (tarifaBase + extraProteccion);
    }

    @Override
    public String obtenerResumen() {
        String nombreRem = (getRemitente() != null) ? getRemitente().getNombre() : "ID " + getRemitenteId();
        return "[PAQUETE] " + getCodigo() + " | Remitente: " + nombreRem
                + " | Cant: " + getCantidadEnvios() + " | Tamaño: " + tamano
                + " | Protección: " + proteccion + " | Estado: " + getEstado()
                + " | Total: $" + calcularValor();
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        this.tamano = tamano;
    }

    public String getProteccion() {
        return proteccion;
    }

    public void setProteccion(String proteccion) {
        this.proteccion = proteccion;
    }
}