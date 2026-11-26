package modelo;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import excepciones.*;

public final class Reserva {
    private final int id, personas;
    private final String huesped;
    private final Habitacion habitacion;
    private final LocalDate entrada,salida;
    private final boolean desayuno,parqueadero,salidaTardia;
    private final BigDecimal minibar;
    public Reserva(int id,String huesped,Habitacion habitacion,LocalDate entrada,LocalDate salida,int personas,boolean desayuno,boolean parqueadero,boolean salidaTardia,BigDecimal minibar){
        if(huesped==null || huesped.trim().isEmpty() || huesped.trim().length()>100) throw new DatosInvalidosException("Ingrese un huésped de 1 a 100 caracteres.");
        if(habitacion==null) throw new DatosInvalidosException("Seleccione una habitación.");
        if(entrada==null || salida==null || !salida.isAfter(entrada)) throw new FechasInvalidasException("La salida debe ser posterior a la entrada.");
        habitacion.validarCapacidad(personas);
        if(minibar==null || minibar.signum()<0 || minibar.scale()>2 || minibar.compareTo(new BigDecimal("9999999999.99"))>0) throw new MinibarInvalidoException("Ingrese un consumo válido, no negativo y con máximo dos decimales.");
        if(!(habitacion instanceof ConMinibar) && minibar.signum()!=0) throw new MinibarInvalidoException("Esta habitación no ofrece minibar.");
        this.id=id;this.huesped=huesped.trim();this.habitacion=habitacion;this.entrada=entrada;this.salida=salida;this.personas=personas;
        this.desayuno=desayuno;this.parqueadero=parqueadero;this.salidaTardia=salidaTardia;this.minibar=minibar;
    }
    public int getId(){return id;} public String getHuesped(){return huesped;} public Habitacion getHabitacion(){return habitacion;}
    public LocalDate getEntrada(){return entrada;} public LocalDate getSalida(){return salida;} public int getPersonas(){return personas;}
    public boolean isDesayuno(){return desayuno;} public boolean isParqueadero(){return parqueadero;} public boolean isSalidaTardia(){return salidaTardia;}
    public BigDecimal getMinibar(){return minibar;}
    public long getNoches(){return ChronoUnit.DAYS.between(entrada,salida);}
    public long calcularAlojamiento(){return alojamientoEntre(entrada,salida);}
    public long alojamientoMes(YearMonth mes){return alojamientoEntre(mes.atDay(1),mes.plusMonths(1).atDay(1));}
    private long alojamientoEntre(LocalDate desde,LocalDate hasta){
        LocalDate inicio=entrada.isAfter(desde)?entrada:desde;
        LocalDate fin=salida.isBefore(hasta)?salida:hasta;
        long total=0;
        for(LocalDate d=inicio;d.isBefore(fin);d=d.plusDays(1)) total+=habitacion.precioNoche(d,personas,getNoches());
        return total;
    }
    public long calcularOpcionales(){return (desayuno?25000L*personas*getNoches():0)+(parqueadero?15000L*getNoches():0)+(salidaTardia?50000:0);}
    public BigDecimal calcularMinibar(){return habitacion instanceof ConMinibar servicio?servicio.calcularMinibar(minibar):BigDecimal.ZERO;}
    public BigDecimal calcularTotal(){return BigDecimal.valueOf(calcularAlojamiento()+calcularOpcionales()).add(calcularMinibar());}
}
