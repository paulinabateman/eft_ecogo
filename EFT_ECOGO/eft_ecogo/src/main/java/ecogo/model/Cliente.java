package ecogo.model;

public class Cliente {

    Private String rut;
    private String nombre;
    private String telefono;

    public Cliente(String rut, String nombre, String telefono){
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getRut(){
        return rut;
    }
    public void setRut(String rut){
        String valor = rut == null ? "" : rut.trim();
        if (!valor.matches("\\d{8}")){
            throw new IllegalArgumentException("El RUT debe tener 8 digitos, sin puntos, guion ni digito"
                        + "Verificador. Si es menor a 10 millones, anteponga un 0 (ej.: 08765432).");
        }
        int numero = Integer.parseInt(valor);
        if(numero < 1_000_000) || numero > 49_999_999){
            throw new IllegalArgumentException("EL RUT debe estar entre 01000000 y 49999999");
        }
        this.rut = valor;
    }


}
