package modelo;
public final class Doble extends Habitacion implements ConMinibar {
    public Doble(int numero,int piso){super(numero,piso,3);}
    public String getTipo(){return "DOBLE";}
    protected long tarifaBase(int personas){return 180000+(personas==3?40000:0);}
}
