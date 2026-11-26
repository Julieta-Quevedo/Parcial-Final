package modelo;
import java.time.LocalDate;
import java.time.MonthDay;

public abstract class Habitacion {
    private final int numero, piso, capacidad;
    protected Habitacion(int numero, int piso, int capacidad) {
        if (numero < 100 || numero > 999 || numero / 100 != piso)
            throw new excepciones.NumeroHabitacionInvalidoException("El número debe tener tres dígitos y comenzar por el piso.");
        this.numero=numero; this.piso=piso; this.capacidad=capacidad;
    }
    public int getNumero(){return numero;}
    public int getPiso(){return piso;}
    public int getCapacidad(){return capacidad;}
    public abstract String getTipo();
    protected abstract long tarifaBase(int personas);
    protected long aplicarDescuento(long tarifa, long noches){return tarifa;}
    public final long precioNoche(LocalDate fecha, int personas, long noches) {
        validarCapacidad(personas);
        long tarifa=tarifaBase(personas);
        MonthDay dia=MonthDay.from(fecha);
        if (!dia.isBefore(MonthDay.of(12,15)) || !dia.isAfter(MonthDay.of(1,15))) tarifa=tarifa*125/100;
        return aplicarDescuento(tarifa,noches);
    }
    public final void validarCapacidad(int personas){
        if(personas<1 || personas>capacidad) throw new excepciones.CapacidadExcedidaException("La habitación "+numero+" permite entre 1 y "+capacidad+" personas.");
    }
    @Override public String toString(){return numero+" - "+getTipo()+" (máx. "+capacidad+")";}
}
