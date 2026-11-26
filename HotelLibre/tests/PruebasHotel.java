import modelo.*;
import patron.ReservaBuilder;
import excepciones.*;
import java.time.*;
import java.math.BigDecimal;
public class PruebasHotel {
    static ReservaBuilder b(Habitacion h,String i,String s,int p){return new ReservaBuilder("Huésped",h,LocalDate.parse(i),LocalDate.parse(s),p);}
    static void igual(String n,long e,long r){if(e!=r)throw new AssertionError(n+": esperado "+e+", real "+r);System.out.println("OK: "+n+" = "+r);}
    static void falla(Class<? extends RuntimeException> t,Runnable a){try{a.run();}catch(RuntimeException e){if(t.isInstance(e)){System.out.println("OK: "+t.getSimpleName());return;}throw e;}throw new AssertionError("No se lanzó "+t.getSimpleName());}
    public static void main(String[] args){
        Habitacion sencilla=new Sencilla(204,2),doble=new Doble(310,3),suite=new Suite(501,5);
        Reserva r1=b(sencilla,"2026-11-20","2026-11-23",1).desayuno(true).build();igual("Caso 1 total",435000,r1.calcularTotal().longValueExact());
        Reserva r2=b(doble,"2026-12-12","2026-12-18",3).parqueadero(true).desayuno(true).minibar(new BigDecimal("85000")).build();igual("Caso 2 alojamiento",1485000,r2.calcularAlojamiento());igual("Caso 2 total",2126150,r2.calcularTotal().longValueExact());
        Reserva r3=b(suite,"2026-12-28","2027-01-03",4).salidaTardia(true).minibar(new BigDecimal("140000")).build();igual("Caso 3 alojamiento",2362500,r3.calcularAlojamiento());igual("Caso 3 total",2579100,r3.calcularTotal().longValueExact());igual("Caso 3 diciembre",1575000,r3.alojamientoMes(YearMonth.of(2026,12)));igual("Caso 3 enero",787500,r3.alojamientoMes(YearMonth.of(2027,1)));
        igual("Caso 4 total",1050000,b(new Suite(502,5),"2026-11-25","2026-11-28",2).build().calcularTotal().longValueExact());
        falla(CapacidadExcedidaException.class,()->b(sencilla,"2026-11-20","2026-11-23",2).build());
        falla(HabitacionOcupadaException.class,()->b(doble,"2026-12-17","2026-12-20",3).disponibilidad(r->true).build());
        falla(FechasInvalidasException.class,()->b(sencilla,"2026-11-20","2026-11-20",1).build());
        falla(MinibarInvalidoException.class,()->b(sencilla,"2026-11-20","2026-11-21",1).minibar(BigDecimal.ONE).build());
        igual("15 enero",150000,b(sencilla,"2027-01-15","2027-01-16",1).build().calcularAlojamiento());
        igual("16 enero",120000,b(sencilla,"2027-01-16","2027-01-17",1).build().calcularAlojamiento());
    }
}
