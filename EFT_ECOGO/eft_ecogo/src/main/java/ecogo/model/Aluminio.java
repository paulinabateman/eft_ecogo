 package ecogo.model;

import ecogo.model.Cliente;
import ecogo.model.Material;
import ecogo.model.Preparable;

import java.util.List;

public class Aluminio extends Material implements Preparable {

    private String envase;
    private boolean compactado;

    public Aluminio(Cliente cliente, String sucursal, int pesoGramos, String envase, boolean compactado){
        super(cliente, sucursal, pesoGramos);
        setEnvase(envase);
        this.compactado = compactado;
    }

    public static final String TIPO = "Aluminio";
    public static final List<String> ENVASES = List.of("Lata", "otro");

    private static final int TASA_POR_KG = 1200;

    public String getEnvase(){
        return envase;
    }

    public void setEnvase (String envase){
        this.envase = validarOpcion(envase, ENVASES, "el tipo de envase");
    }

    public boolean isCompactado(){
        return compactado;
    }

    public void setCompactado(boolean compactado){
        this.compactado = compactado;
    }

    @Override
    public boolean estaPreparado(){
        return compactado;
    }

    @Override
    public String getTipo(){
        return TIPO;
    }

    @Override
    public int calcularPuntos(){
        if(estaPreparado()){
            return calcularConBonificacion(TASA_POR_KG, BONIFICACION_PREPARADO);
        }
        return calcularConBonificacion(TASA_POR_KG);
    }

    @Override
    public String getDetalle() {
        return "Envase" + envase + "| Compactado" + (compactado ? "si" : "no");

    }
}
