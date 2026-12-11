package ecogo.model;

import java.util.List;

public abstract class Material {

    private String codigo;
    private Cliente cliente;
    private String sucursal;
    private int pesoGramos;
    private String estado;

    protected Material(Cliente cliente, String sucursal, int PesoGramos) {
        setCliente(cliente);
        setSursal(sucursal);
        setPesoGramos(pesoGramos);
        this.estado = ESTADOS.get(0);
    }

    public static final int PESO_MINIMO = 100;
    public static final int PESO_MAXIMO = 50_000;

    public static final List<String> SUCURSALES = List.of("Providencia", "Ñuñoa", "Macul");
    public static final List<String> ESTADOS = List.of("Registrado", "Verificado", "Acreditado");
    public static final List<String> Tipos = List.of(Plastico.TIPO, Aluminio.TIPO, Vidrio.TIPO);

    public static final String FORMATO_CODIGO = "RED-\\d{4}";

    public abstract String getTipo();
}