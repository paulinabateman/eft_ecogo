package ecogo.model;

import java.util.List;

public class Plastico extends Material implements Preparable{

    private String resina;
    private boolean lavado;

    public Plastico(Cliente cliente, String sucursal, int pesoGramos, String resina, boolean lavado) {
        super(cliente, sucursal, pesoGramos);
        setResina(resina);
        this.lavado = lavado;
    }

    public static final String TIPO = "Plástico";
    public static final List<String> RESINAS = List.of("PET", "HDPE", "PP");

    private static final int TASA_POR_KG = 750;
    private static final String RESINA_PET = "PET";
    private static final int BONIFICACION_PET = 5;


    public String getResina() {
        return resina;
    }

    public void setResina(String resina) {
        this.resina = validarOpcion(resina, RESINAS,"el tipo de resina");}

    public boolean isLavado() {
        return lavado;}

    public void setLavado(boolean lavado) {
        this.lavado = lavado;
    }

    @Override
    public boolean estaPreparado() {
        return lavado;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularPuntos() {
        int bonificacion  = 0;
        if(resina.equals(RESINA_PET)){
            bonificacion += BONIFICACION_PET;
        }
        if(estaPreparado()){
            bonificacion += BONIFICACION_PREPARADO;
        }
        return calcularConBonificacion(TASA_POR_KG, bonificacion);
    }

    @Override
    public String getDetalle() {
        return "Resina " + resina + " | Lavado: " + (lavado ? "sí" : "no");
    }
}
