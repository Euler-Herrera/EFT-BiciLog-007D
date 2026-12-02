package cl.duoc.bicilog.model;

public abstract class OrdenEnvio implements Resumible {
    private int id;
    private String codigo;
    private String descripcion;
    private int cantidadEnvios;
    private String estado;
    private int remitenteId;
    private Remitente remitente;

    public OrdenEnvio() {
    }

    public OrdenEnvio(int id, String codigo, String descripcion, int cantidadEnvios,
                      String estado, int remitenteId, Remitente remitente) {
        this.id = id;
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadEnvios = cantidadEnvios;
        this.estado = estado;
        this.remitenteId = remitenteId;
        this.remitente = remitente;
    }

    public abstract String getTipoEnvio();

    public abstract int calcularValor();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCantidadEnvios() {
        return cantidadEnvios;
    }

    public void setCantidadEnvios(int cantidadEnvios) {
        this.cantidadEnvios = cantidadEnvios;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getRemitenteId() {
        return remitenteId;
    }

    public void setRemitenteId(int remitenteId) {
        this.remitenteId = remitenteId;
    }

    public Remitente getRemitente() {
        return remitente;
    }

    public void setRemitente(Remitente remitente) {
        this.remitente = remitente;
    }

    @Override
    public String toString() {
        return codigo + " - " + descripcion;
    }
}