package modelo;
public final class Suite extends Habitacion implements ConMinibar {
    public Suite(int numero,int piso){super(numero,piso,4);}
    public String getTipo(){return "SUITE";}
    protected long tarifaBase(int personas){return 350000;}
    protected long aplicarDescuento(long tarifa,long noches){return noches>=5?tarifa*90/100:tarifa;}
}
