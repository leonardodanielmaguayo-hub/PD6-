En este escrito se tiene la explicacion detallada de la modificacion y resultado de la PD6.

*Modificaciones*

\Listado de las editoriales que ya cubrieron la totalidad de su reservación/

\Listado del saldo pendiente de las reservaciones que tengan las editoriales/

*Descripcion de lo solicitado*
Para que corra en la terminal, después de cargar los datos iniciales, Main llama primero a mostrarEstadoPagosEditoriales, luego a mostrarSaldosReservaciones y finalmente muestra el menú. Así, las dos funciones nuevas salen por separado antes de que el usuario elija una opción. (se manero menu pero estas dos funciones no lo requieren)

*1. Estado de pago por editorial*
El método obtiene la lista de editoriales con listarEditoriales y la lista de reservaciones con listarReservas. Luego recorre las reservaciones de cada editorial y suma sus costos y saldos pendientes. ya que el programa ya tenia esta funcion, aun que por cada stand y editorial por separado en el menu. 

Para relacionarlas usa el ID de la editorial de Reserva y el ID de Editorial. Si no encuentra reservaciones, muestra que la editorial no tiene ninguna; si el saldo acumulado es cero, indica que cubrió el pago; si queda saldo, la muestra como pendiente.

*2. Saldo por reservación*
El segundo método vuelve a consultar editoriales y reservaciones. Prepara una union o se entrelaza para asociar el ID de cada editorial con su nombre y después recorre cada reservación. Para mostrar sus cifras usa getCostoTotal y getSaldoPendiente.

Lo que hace es: pagado = costo total − saldo pendiente. Muestra esos valores para cada reservación y, al final, suma los costos y saldos de todas para dar los totales generales.

*NOTA* 
No fue necesario consultar los pagos uno por uno: el sistema ya guarda el saldo pendiente en cada reservación cuando registra un abono. Los métodos nuevos reutilizan las consultas existentes del controlador para leer esa información. Ya que se almacenan en la base de datos los pagos o abonos hechos.