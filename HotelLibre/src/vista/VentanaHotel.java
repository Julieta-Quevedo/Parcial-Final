package vista;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import modelo.*;
import patron.ReservaBuilder;
import persistencia.*;
import excepciones.*;

public final class VentanaHotel extends JFrame {
    private final ReservaDAO dao=new ReservaDAOJDBC();
    private final JTextField huesped=new JTextField(16), entrada=new JTextField(10), salida=new JTextField(10), personas=new JTextField(5), minibar=new JTextField(10);
    private final JComboBox<Habitacion> habitacion=new JComboBox<>();
    private final JCheckBox desayuno=new JCheckBox("Desayuno"), parqueadero=new JCheckBox("Parqueadero"), tardia=new JCheckBox("Salida tardía");
    private final JTextField fechaConsulta=new JTextField(LocalDate.now().toString(),10), mesConsulta=new JTextField(YearMonth.now().toString(),7);
    private final JLabel estado=new JLabel("Nueva reserva"), resultado=new JLabel(" ");
    private final DefaultTableModel tablaModelo=new DefaultTableModel(new String[]{"ID","Huésped","Habitación","Tipo","Entrada","Salida","Personas","Alojamiento","Opcionales","Minibar c/IVA","Total"},0){
        @Override public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable tabla=new JTable(tablaModelo);
    private List<Reserva> registros=List.of();
    private int idEdicion=0;
    private final NumberFormat moneda=NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"));
    public VentanaHotel(){
        super("HotelLibre | Gestión de reservas");setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(1190,650);setLocationRelativeTo(null);
        JPanel raiz=new JPanel(new BorderLayout(10,10));raiz.setBorder(BorderFactory.createEmptyBorder(14,14,14,14));setContentPane(raiz);
        JLabel titulo=new JLabel("HotelLibre — Reservas");titulo.setFont(titulo.getFont().deriveFont(Font.BOLD,24f));
        JPanel norte=new JPanel(new BorderLayout());norte.add(titulo,BorderLayout.NORTH);
        JPanel formulario=new JPanel(new GridLayout(2,6,6,8));formulario.setBorder(BorderFactory.createTitledBorder("Datos de la reserva | fechas AAAA-MM-DD"));
        campo(formulario,"Huésped",huesped);campo(formulario,"Habitación",habitacion);campo(formulario,"Personas",personas);
        campo(formulario,"Entrada",entrada);campo(formulario,"Salida",salida);campo(formulario,"Minibar sin IVA",minibar);
        JPanel centro=new JPanel(new BorderLayout());centro.add(formulario,BorderLayout.CENTER);
        JPanel opc=new JPanel(new FlowLayout(FlowLayout.LEFT));opc.add(desayuno);opc.add(parqueadero);opc.add(tardia);centro.add(opc,BorderLayout.SOUTH);norte.add(centro,BorderLayout.CENTER);
        JPanel acciones=new JPanel(new FlowLayout(FlowLayout.LEFT));acciones.add(boton("Nuevo / limpiar",this::limpiar));acciones.add(boton("Guardar",this::guardar));acciones.add(boton("Editar seleccionado",this::cargarSeleccion));acciones.add(boton("Eliminar seleccionado",this::eliminar));acciones.add(boton("Recargar / reconectar",()->{cargarHabitaciones();mostrarTodas();limpiar();}));acciones.add(estado);
        norte.add(acciones,BorderLayout.SOUTH);raiz.add(norte,BorderLayout.NORTH);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);tabla.setAutoCreateRowSorter(true);tabla.setRowHeight(25);tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] anchos={45,135,85,90,100,100,70,120,120,120,130};for(int i=0;i<anchos.length;i++)tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        raiz.add(new JScrollPane(tabla),BorderLayout.CENTER);
        JPanel sur=new JPanel(new BorderLayout());sur.setBorder(BorderFactory.createTitledBorder("Consultas de negocio"));
        JPanel filtros=new JPanel(new FlowLayout(FlowLayout.LEFT));filtros.add(new JLabel("Fecha:"));filtros.add(fechaConsulta);filtros.add(boton("Ocupadas en la fecha",()->{
            LocalDate f=fecha(fechaConsulta.getText());mostrar(dao.ocupadasEn(f));resultado.setText("Habitaciones ocupadas el "+f+": "+registros.size());
        }));filtros.add(new JLabel("Mes (AAAA-MM):"));filtros.add(mesConsulta);filtros.add(boton("Ingresos por tipo",()->{
            YearMonth mes;try{mes=YearMonth.parse(mesConsulta.getText().trim());}catch(DateTimeParseException e){throw new FechasInvalidasException("Use el formato AAAA-MM para el mes.");}
            StringBuilder s=new StringBuilder("Alojamiento "+mes+": ");dao.ingresosPorTipo(mes).forEach((tipo,total)->s.append(tipo).append(": ").append(moneda.format(total)).append("    "));resultado.setText(s.toString());
        }));filtros.add(boton("Ver todas",this::mostrarTodas));sur.add(filtros,BorderLayout.NORTH);sur.add(resultado,BorderLayout.SOUTH);raiz.add(sur,BorderLayout.SOUTH);
        habitacion.addActionListener(e->habilitarCampos());limpiar();SwingUtilities.invokeLater(()->ejecutar(()->{cargarHabitaciones();mostrarTodas();limpiar();}));
    }
    private void campo(JPanel p,String etiqueta,JComponent control){p.add(new JLabel(etiqueta));p.add(control);}
    private JButton boton(String nombre,Runnable accion){JButton b=new JButton(nombre);b.addActionListener(e->ejecutar(accion));return b;}
    private void ejecutar(Runnable accion){try{accion.run();}catch(RuntimeException e){JOptionPane.showMessageDialog(this,e.getMessage()==null?"No se pudo completar la operación.":e.getMessage(),"Aviso",JOptionPane.ERROR_MESSAGE);}}
    private LocalDate fecha(String texto){try{return LocalDate.parse(texto.trim());}catch(DateTimeParseException e){throw new FechasInvalidasException("Ingrese fechas válidas con formato AAAA-MM-DD.");}}
    private int numeroPersonas(){try{return Integer.parseInt(personas.getText().trim());}catch(NumberFormatException e){throw new CapacidadExcedidaException("Ingrese un número entero de personas.");}}
    private BigDecimal consumo(){try{return minibar.isEnabled()&&!minibar.getText().isBlank()?new BigDecimal(minibar.getText().trim().replace(',','.')):BigDecimal.ZERO;}catch(NumberFormatException e){throw new MinibarInvalidoException("Ingrese un valor de minibar sin separadores de miles.");}}
    private void habilitarCampos(){boolean activo=habitacion.getSelectedItem() instanceof ConMinibar;minibar.setEnabled(activo);if(!activo)minibar.setText("0");}
    private void cargarHabitaciones(){List<Habitacion> lista=dao.listarHabitaciones();habitacion.removeAllItems();for(Habitacion h:lista)habitacion.addItem(h);habilitarCampos();}
    private void limpiar(){idEdicion=0;huesped.setText("");entrada.setText(LocalDate.now().toString());salida.setText(LocalDate.now().plusDays(1).toString());personas.setText("1");desayuno.setSelected(false);parqueadero.setSelected(false);tardia.setSelected(false);minibar.setText("0");if(habitacion.getItemCount()>0)habitacion.setSelectedIndex(0);habilitarCampos();tabla.clearSelection();estado.setText("Nueva reserva");}
    private void guardar(){Reserva r=new ReservaBuilder(huesped.getText(),(Habitacion)habitacion.getSelectedItem(),fecha(entrada.getText()),fecha(salida.getText()),numeroPersonas()).id(idEdicion).desayuno(desayuno.isSelected()).parqueadero(parqueadero.isSelected()).salidaTardia(tardia.isSelected()).minibar(consumo()).disponibilidad(dao::ocupada).build();if(idEdicion==0)dao.guardar(r);else dao.editar(r);limpiar();mostrarTodas();resultado.setText("Reserva guardada correctamente.");}
    private Reserva seleccion(){int fila=tabla.getSelectedRow();if(fila<0)throw new DatosInvalidosException("Seleccione una reserva en la tabla.");return registros.get(tabla.convertRowIndexToModel(fila));}
    private void cargarSeleccion(){Reserva r=seleccion();idEdicion=r.getId();huesped.setText(r.getHuesped());entrada.setText(r.getEntrada().toString());salida.setText(r.getSalida().toString());personas.setText(String.valueOf(r.getPersonas()));for(int i=0;i<habitacion.getItemCount();i++)if(habitacion.getItemAt(i).getNumero()==r.getHabitacion().getNumero()){habitacion.setSelectedIndex(i);break;}desayuno.setSelected(r.isDesayuno());parqueadero.setSelected(r.isParqueadero());tardia.setSelected(r.isSalidaTardia());minibar.setText(r.getMinibar().toPlainString());habilitarCampos();estado.setText("Editando reserva #"+idEdicion);}
    private void eliminar(){Reserva r=seleccion();if(JOptionPane.showConfirmDialog(this,"¿Eliminar la reserva #"+r.getId()+"?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){dao.eliminar(r.getId());limpiar();mostrarTodas();resultado.setText("Reserva eliminada.");}}
    private void mostrarTodas(){mostrar(dao.listar());resultado.setText("Reservas registradas: "+registros.size());}
    private void mostrar(List<Reserva> lista){registros=lista;tablaModelo.setRowCount(0);for(Reserva r:lista)tablaModelo.addRow(new Object[]{r.getId(),r.getHuesped(),r.getHabitacion().getNumero(),r.getHabitacion().getTipo(),r.getEntrada(),r.getSalida(),r.getPersonas(),moneda.format(r.calcularAlojamiento()),moneda.format(r.calcularOpcionales()),moneda.format(r.calcularMinibar()),moneda.format(r.calcularTotal())});}
}
