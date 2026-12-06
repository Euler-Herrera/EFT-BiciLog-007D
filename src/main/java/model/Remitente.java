package model;

import java.util.Objects;

public class Remitente {

    private static final String REGEX_CODIGO = "^ENT-\\d{4}$";
    private static final String REGEX_CORREO = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    private String codigo;
    private String nombre;
    private String correo;

    public Remitente(String codigo, String nombre, String correo) throws ValidacionException {
        setCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getCodigo() {
        return codigo;
    }

    public final void setCodigo(String codigo) throws ValidacionException {
        if (codigo == null || !codigo.trim().matches(REGEX_CODIGO)) {
            throw new ValidacionException("El código del remitente debe tener el formato ENT-0000 (ej. ENT-0001).");
        }
        this.codigo = codigo.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) throws ValidacionException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidacionException("El nombre del remitente es obligatorio y no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public final void setCorreo(String correo) throws ValidacionException {
        if (correo == null || !correo.trim().matches(REGEX_CORREO)) {
            throw new ValidacionException("El correo del remitente es obligatorio y debe tener un formato válido.");
        }
        this.correo = correo.trim();
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Remitente that)) return false;
        return Objects.equals(codigo, that.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}