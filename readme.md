# Gestión de feria editorial

Aplicación de consola Java con dos capas (modelo y controlador), patrón Observer y persistencia JDBC en PostgreSQL. Requiere JDK 17. El esquema y los datos iniciales están en `database_cloud.sql`.

## Preparar la base de datos en la nube

1. Crea una base de datos PostgreSQL en Supabase, Neon u otro proveedor compatible. Habilita conexiones SSL y permite conexiones desde la red desde la que ejecutarás la aplicación.
2. Abre el editor SQL del proveedor, copia el contenido de `database_cloud.sql` y ejecútalo contra la base de datos deseada. El script crea las cuatro tablas e inserta UADY, Larousse, SEP y los tres stands iniciales. Puede ejecutarse de nuevo sin duplicar esos registros.
3. En los datos de conexión del proveedor, identifica el host, puerto, nombre de base de datos, usuario y contraseña. No guardes la contraseña en el código ni en Git.


## Uso y reglas

- Las fechas se ingresan en formato `AAAA-MM-DD`.
- Una reservación solo puede crearse para un stand disponible. Su costo total es el precio del stand.
- Los abonos deben ser positivos, no superar el saldo pendiente, corresponder a la editorial de la reservación y quedar registrados como máximo en la fecha de vencimiento.
- Al liquidar el saldo, la reservación pasa a `PAGADA`. Al cerrar una reservación, el stand reservado vuelve a estar disponible.
- Las notificaciones se muestran en consola y quedan disponibles en la opción **Ver mensajes del sistema** durante la ejecución actual.
