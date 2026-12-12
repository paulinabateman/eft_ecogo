package ecogo.model;

import java.util.List;

public class Vidrio extends Material{


    private String color;
    private boolean retornable;

    public Vidrio(Cliente cliente,String sucursal, int pesoGramos, String color, boolean retornable){
        super(cliente, sucursal, pesoGramos);
        setColor(color);
        this.retornable = retornable;
    }

    public static final String TIPO = "Vidrio";
    public static final List<String> COLORES = List.of("Transparente", "De color");

    public static final int TASA_POR_KG = 150;
    public static final int BONIFICACION_RETORNABLE = 15;


    public String getColor(){
        return color;
    }

    public void setColor(String color){
        this.color = validarOpcion(color, COLORES, "el color del vidrio");
    }

    public boolean isRetornable(){
        return retornable;
    }

    public void setRetornable(boolean retornable){
        this.retornable = retornable;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularPuntos() {
        if( retornable){
            return  calcularConBonificacion(TASA_POR_KG, BONIFICACION_RETORNABLE);
        }
        return calcularConBonificacion(TASA_POR_KG, BONIFICACION_RETORNABLE);
    }

    @Override
    public String getDetalle() {
        return "Color" + color + "|Retornable:" + (retornable ? "si" : "no");
    }
}
