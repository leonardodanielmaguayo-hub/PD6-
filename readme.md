# Gestión de feria editorial

Aplicación de consola Java con arquitectura de dos capas (modelo y controlador), patrón Observer y persistencia JDBC en PostgreSQL. Requiere JDK 17 o posterior. El esquema y los datos iniciales están en `database_cloud.sql`.

## Preparar la base de datos en la nube

1. Crea una base de datos PostgreSQL en Supabase, Neon u otro proveedor compatible. Habilita conexiones SSL y permite conexiones desde la red desde la que ejecutarás la aplicación.
2. Abre el editor SQL del proveedor, copia el contenido de `database_cloud.sql` y ejecútalo contra la base de datos deseada. El script crea las cuatro tablas e inserta UADY, Larousse, SEP y los tres stands iniciales. Puede ejecutarse de nuevo sin duplicar esos registros.
3. En los datos de conexión del proveedor, identifica el host, puerto, nombre de base de datos, usuario y contraseña. No guardes la contraseña en el código ni en Git.

## Preparar Visual Studio Code

1. Instala un JDK 17+ y las extensiones **Extension Pack for Java** de Microsoft.
2. Descarga el controlador JDBC de PostgreSQL desde [jdbc.postgresql.org/download](https://jdbc.postgresql.org/download/) (archivo `postgresql-*.jar`).
3. En VS Code abre la paleta de comandos (`Ctrl+Shift+P`), ejecuta **Java: Configure Classpath** y agrega el JAR como biblioteca referenciada. También puedes conservar el JAR fuera del repositorio y usarlo directamente en los comandos de abajo.
4. Configura las variables de entorno en la terminal integrada de PowerShell (sustituye los valores por los del proveedor):

   ```powershell
   $env:DB_URL = "jdbc:postgresql://HOST:5432/BASE_DE_DATOS?sslmode=require"
   $env:DB_USER = "USUARIO"
   $env:DB_PASSWORD = "CONTRASENA"
   ```

   Mantén esta terminal abierta para que la aplicación herede las variables. `DB_URL`, `DB_USER` y `DB_PASSWORD` son obligatorias.

## Compilar y ejecutar

Desde la raíz del proyecto, en PowerShell, sustituye la ruta al JAR por su ubicación local:

```powershell
javac -cp ".;C:\ruta\postgresql-42.7.7.jar" codigo\Main.java controlador\*.java modelo\*.java
java -cp ".;C:\ruta\postgresql-42.7.7.jar" codigo.Main
```

Si agregaste el controlador con **Java: Configure Classpath**, abre `codigo\Main.java` y usa **Run Java**. Al iniciar, el programa comprueba la conexión, completa datos iniciales solo si las tablas de editoriales o stands están vacías, y presenta el menú interactivo.

Antes del menú, muestra el estado de pago acumulado por editorial y el detalle del total, lo pagado y el saldo pendiente de cada reservación.

## Uso y reglas

- Las fechas se ingresan en formato `AAAA-MM-DD`.
- Una reservación solo puede crearse para un stand disponible. Su costo total es el precio del stand.
- Los abonos deben ser positivos, no superar el saldo pendiente, corresponder a la editorial de la reservación y quedar registrados como máximo en la fecha de vencimiento.
- Al liquidar el saldo, la reservación pasa a `PAGADA`. Al cerrar una reservación, el stand reservado vuelve a estar disponible.
- Las notificaciones se muestran en consola y quedan disponibles en la opción **Ver mensajes del sistema** durante la ejecución actual.
