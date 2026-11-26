package modelo;
public final class Sencilla extends Habitacion {
    public Sencilla(int numero,int piso){super(numero,piso,1);}
    public String getTipo(){return "SENCILLA";}
    protected long tarifaBase(int personas){return 120000;}
}
