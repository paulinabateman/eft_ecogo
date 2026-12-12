package cl.duoc.ecogo.model;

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
}
