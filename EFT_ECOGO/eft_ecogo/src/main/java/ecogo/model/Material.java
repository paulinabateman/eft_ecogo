package ecogo.model;

import java.util.List;

public abstract class Material {

    private String codigo;
    private Cliente cliente;
    private String sucursal;
    private int pesoGramos;
    private String estado;

    protected Material(Cliente cliente, String sucursal, int pesoGramos) {
        setCliente(cliente);
        setSucursal(sucursal);
        setPesoGramos(pesoGramos);
        this.estado = ESTADOS.get(0);
    }

    public static final int PESO_MINIMO = 100;
    public static final int PESO_MAXIMO = 50_000;

    public static final List<String> SUCURSALES = List.of("Providencia", "Ñuñoa", "Macul");
    public static final List<String> ESTADOS = List.of("Registrado", "Verificado", "Acreditado");
    public static final List<String> TIPOS = List.of(Plastico.TIPO, Aluminio.TIPO, Vidrio.TIPO);

    private static final String FORMATO_CODIGO = "REC-\\d{4}";

    public abstract String getTipo();

    public abstract int calcularPuntos();

    public abstract String getDetalle();



    protected  int calcularConBonificacion(int tasaPorKg, int porcentajeBonificacion) {
        long numerador = (long) pesoGramos * tasaPorKg * (100 + porcentajeBonificacion);
        return (int) Math.round(numerador / 100_000.0);
    }

    protected  int calcularConBonificacion(int tasaPorKg) {
        return calcularConBonificacion(tasaPorKg, 0);
    }

    protected static String validarOpcion(String valor, List<String> opciones, String nombre){
        if( valor == null || !opciones.contains(valor)){
            throw new IllegalArgumentException("Debe seleccionar " + nombre + ": "
                    + String.join(", ", opciones) + ".");
        }
        return valor;
    }

    public boolean esModificable() {
        return ESTADOS.indexOf(estado) < ESTADOS.size() -1;
    }

    public String siguienteEstado(){
        if (!esModificable()) {
            throw new IllegalStateException("El material " + codigo + " ya está " + estado
                    + ": no puede cambiar de estado.");
        }
        return ESTADOS.get(ESTADOS.indexOf(estado) + 1);
    }

    public boolean permiteCambioA(String nuevo) {
        return estado.equals(nuevo) || (esModificable() && siguienteEstado().equals(nuevo));
    }

    public void cambiarEstado(String nuevo){
        validarOpcion(nuevo,ESTADOS,"el estado");
        if (nuevo.equals(estado)){
            return;
        }
        if (!esModificable()) {
            throw new IllegalStateException("El material " + codigo + " ya está " + estado
            + ": no puede cambiar de estado.");
        }

        if(!permiteCambioA(nuevo)){
            throw new IllegalStateException("El estado solo puede avanzar de " + estado + " a "
            + siguienteEstado() + "; no puede pasar a " + nuevo +  ".");
        }
        this.estado= nuevo;
    }

    public String getCodigo(){
        return codigo;
    }

    public void setCodigo(String codigo){
        if (this.codigo != null){
            throw new IllegalArgumentException("El código " + this.codigo + " no puede modificarse.");
        }
        if(codigo == null || !codigo.matches(FORMATO_CODIGO)){
            throw new IllegalArgumentException("El código debe tener el formato REC-0000 (ej.: REC-0001).");
        }
        this.codigo = codigo;
    }

    public Cliente getCliente(){
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if(cliente == null) {
            throw new IllegalArgumentException("Debe indicar el cliente que entrega el material.");
        }
        this.cliente = cliente;
    }

    public String getSucursal() {
        return sucursal;
    }

    public void setSucursal(String sucursal) {
        this.sucursal = validarOpcion(sucursal, SUCURSALES, "la sucursal");
    }

    public int getPesoGramos(){
        return pesoGramos;
    }

    public void setPesoGramos(int pesoGramos){
        if (pesoGramos< PESO_MINIMO || pesoGramos > PESO_MAXIMO) {
            throw new IllegalArgumentException("El peso debe estar entre 100 y 50.000 gramos.");
        }
        this.pesoGramos = pesoGramos;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado){
        this.estado = validarOpcion(estado, ESTADOS, "el estado");
    }

    @Override
    public String toString(){
        return getTipo() + " " + (codigo == null ? "(sin código)" : codigo);
    }
}