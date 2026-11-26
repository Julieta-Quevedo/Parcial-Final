# HotelLibre — Programación 1

**Estudiante:** Julieta Quevedo González 
**Variante:** 4 — Hotel HotelLibre  
**Motor:** MySQL/MariaDB de XAMPP, mediante JDBC.  
**Interfaz:** Java Swing. **JDK:** 17 o superior.

## Ejecutar en Windows y VS Code

1. Descomprima el ZIP y abra la carpeta `HotelLibre` (la que contiene `src` y `base_datos.sql`) en VS Code con Archivo > Abrir carpeta. No cree un proyecto adicional.
2. Inicie Apache y MySQL en XAMPP. En `http://localhost/phpmyadmin`, abra SQL y ejecute `base_datos.sql` completo. Si ya creó las tablas y las cuatro habitaciones, el script es reutilizable y no borra registros.
3. Descargue MySQL Connector/J desde https://dev.mysql.com/downloads/connector/j/ o el JAR 8.4.0 directamente desde https://repo.maven.apache.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar . Si descarga un ZIP, extraiga el archivo `.jar` (no copie el ZIP). Coloque el JAR dentro de `lib/`. No se incluye porque la descarga desde el entorno de preparación no estaba disponible.
4. Compruebe `java -version` y `javac -version`. Instale Extension Pack for Java de Microsoft en VS Code si falta.
5. Abra `src/vista/Main.java`, pulse Run encima de `main` o seleccione la configuración HotelLibre en Ejecutar y depurar. Alternativamente, haga doble clic en `ejecutar.bat` o ejecute `.\ejecutar.bat` en PowerShell.
6. Si la conexión falla, revise `src/persistencia/Conexion.java`: por defecto usa localhost, puerto 3306, usuario root y contraseña vacía. Ajuste a su configuración local. No publique contraseñas privadas en GitHub. Si el conector no aparece, compruebe que es un JAR y recargue VS Code.

## Uso

Seleccione la habitación, ingrese huésped, fechas (AAAA-MM-DD), personas y servicios. Minibar se ingresa sin IVA y sin separadores de miles. Guardar añade una reserva. Para editar, seleccione la fila, pulse Editar seleccionado, modifique los campos y pulse Guardar. Eliminar pide confirmación. Las consultas permiten buscar ocupación por día e ingresos de alojamiento por tipo y mes. Recargar permite volver a intentar la conexión sin cerrar la ventana.

## Organización y decisiones

- `modelo`: clase abstracta Habitacion, subclases Sencilla, Doble y Suite, interface ConMinibar, y Reserva. Las tarifas se calculan por polimorfismo; la selección del tipo en JDBC solo sirve para reconstruir el objeto.
- `excepciones`: fechas inválidas, capacidad excedida, habitación ocupada y otras validaciones con mensajes.
- `patron`: ReservaBuilder, utilizado en el formulario y al reconstruir registros. Recibe datos obligatorios, métodos encadenables opcionales y comprobación de disponibilidad al guardar.
- `persistencia`: Conexion, interfaz ReservaDAO y ReservaDAOJDBC. Usa PreparedStatement, try-with-resources y transacción al guardar/editar. El DAO vuelve a comprobar cruces después de bloquear la habitación.
- `vista`: Main y VentanaHotel, Swing sin SQL ni tarifas.
- `tests`: pruebas de lógica independientes de MySQL.
- Las noches son desde entrada inclusive hasta salida exclusiva; reservas contiguas no se cruzan. La tarifa doble para una persona se interpreta como $180.000, pues el enunciado no fija otra tarifa. El descuento de suite se aplica al alojamiento incluyendo recargos, y las consultas mensuales reparten las noches entre meses, considerando la duración completa de la reserva para el descuento. No se incluyen opcionales ni minibar en ingresos de alojamiento.

## Casos de prueba del PDF (página 9)

| Caso | Habitación | Entrada a salida | Personas | Servicios | Total esperado COP |
|---|---|---|---:|---|---:|
| 1 | 204 | 2026-11-20 a 2026-11-23 | 1 | Desayuno | 435000 |
| 2 | 310 | 2026-12-12 a 2026-12-18 | 3 | Desayuno, parqueadero, minibar 85000 | 2126150 |
| 3 | 501 | 2026-12-28 a 2027-01-03 | 4 | Salida tardía, minibar 140000 | 2579100 |
| 4 | 502 | 2026-11-25 a 2026-11-28 | 2 | Ninguno | 1050000 |

Use nombres de huésped de prueba. Caso 5: 204 con 2 personas debe mostrar capacidad excedida. Caso 6: después de guardar caso 2, intente 310 del 17 al 20 de diciembre: debe indicar ocupada. Caso 7: fechas iguales deben rechazarse. Caso 8: cierre y abra nuevamente y verifique datos y totales. Pruebe editar, eliminar, y ambas consultas. La ocupación del 17 de diciembre incluye 310; ingresos diciembre: DOBLE 1485000 y SUITE 1575000; enero 2027: SUITE 787500 (si no agregó otras reservas).

Las pruebas de lógica se ejecutan desde `tests/PruebasHotel.java` con Run. La prueba de cruce de fechas allí simula la disponibilidad; el cruce real y la persistencia se deben verificar con XAMPP y el driver instalados. El código se compiló con compatibilidad Java 17 y se ejecutaron las pruebas de lógica. No se verificó la ventana ni la integración real con la base de datos en el entorno de preparación.

## Entrega en GitHub

Cambie el nombre del estudiante arriba. Suba los archivos del proyecto descomprimidos, no el ZIP, al repositorio de GitHub. El parcial requiere commits durante el desarrollo, no uno único al final. Registre avances reales con mensajes descriptivos; no invente historial. Puede hacerlo desde la web de GitHub en varias etapas según sus avances. No hace falta publicar `bin`, el JAR del conector ni credenciales. El docente debe poder reconstruir el proyecto con el código, script e instrucciones anteriores.
