package ecogo.model;

import java.util.List;

public class Plastico extends Material implements Preparable{

    private String resina;
    private boolean lavado;

    public Plastico(Cliente cliente, String sucursal, int pesoGramos,String resina, boolean lavado) {
        super (cliente, sucursal, pesoGramos);
        setResina(resina);
        this.lavado;
    }


}
