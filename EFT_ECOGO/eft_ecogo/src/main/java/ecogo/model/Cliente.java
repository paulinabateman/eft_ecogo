package ecogo.model;

import java.util.Objects;

public class Cliente {

    private String rut;
    private String nombre;
    private String telefono;

    public Cliente(String rut, String nombre, String telefono){
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut){
        String valor = rut == null ? "" : rut.trim();

        if (!valor.matches("\\d{8}")) {
            throw new IllegalArgumentException("El RUT debe tener 8 dígitos, sin puntos, guion ni dígito "
                        + "verificador. Si es menor a 10 millones, anteponga un 0 (ej.: 08765432).");
        }

        int numero = Integer.parseInt(valor);

        if((numero < 1_000_000) || numero > 49_999_999){
            throw new IllegalArgumentException("EL RUT debe estar entre 01000000 y 49999999");
        }

        this.rut = valor;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre){
        String valor = nombre == null ? ""  : nombre.trim();

        if(valor.length() < 3 || valor.length() > 80) {
            throw  new IllegalArgumentException("El nombre  del cliente debe tener entre 3 y 80 caracteres");
        }
        this.nombre = valor;
    }

    public String getTelefono(){
        return telefono;
    }

    public  void setTelefono(String telefono){
        String valor = telefono == null ? "" : telefono.trim();
        if(!valor.matches("9\\d{8}")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos y comenzar con 9 (ej.: 912345678).");
        }
        this.telefono = valor;
    }

    @Override
    public boolean equals(Object otro){
        return otro instanceof Cliente cliente && rut.equals(cliente.rut);
    }

    @Override
    public int hashCode(){
        return Objects.hash(rut);
    }

    @Override
    public String toString(){
        return nombre + "(" + rut + ")";
    }
}
