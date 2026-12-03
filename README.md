# Indumentaria del Cacique

App de escritorio en JavaFX y MySQL para gestionar pedidos de estampado de camisetas.

## Qué necesitas

- JDK 21
- Maven
- MySQL (por ejemplo con XAMPP en el puerto 3306)

## Cómo correrlo

1. Prende MySQL en XAMPP.
2. Corre `scripts/cacique_mysql.sql` en MySQL Workbench o phpMyAdmin (borra la BD `cacique` si ya existía y la vuelve a crear).
3. Si tu MySQL tiene usuario o clave distinta a `root` sin contraseña, cámbialo en `src/main/java/cl/duoc/cacique/conexion/ConexionBD.java`.
4. Ejecuta `cl.duoc.cacique.Launcher` desde IntelliJ o por consola:

```bash
mvn clean javafx:run
```

## Notas

- El proyecto sigue una estructura MVC con DAO/Repository (`model`, `dao`, `repository`, `controller`, `conexion`).
- El diagrama de la base de datos está en `docs/MER.svg`.

## Cómo correrlo en otro PC
1. **Prender MySQL:**
    - Presiona `Win + R`, escribe `services.msc`, busca el servicio `MySQL` (ej. `MySQL80`) y dale a **Iniciar** (que quede *En ejecución*).
    - Si usas XAMPP en vez de MySQL Server, abre XAMPP y dale **Start** a **MySQL** (no tengas los dos prendidos al mismo tiempo porque chocan en el puerto `3306`).
2. **Entrar a MySQL Workbench:**
    - Abre la conexión `root@localhost:3306`.
    - Ingresa la clave de MySQL de ese PC (ej. `1234`, o déjala vacía si estás usando XAMPP).
3. **Crear la base de datos:**
    - En Workbench abre `File` → `Open SQL Script`, selecciona `scripts/cacique_mysql.sql` y ejecútalo con el ícono del rayo (esto crea la BD `cacique` desde cero).
4. **Ajustar la clave en Java:**
    - Abre `src/main/java/cl/duoc/cacique/conexion/ConexionBD.java` y deja `CLAVE` igual a la contraseña con la que entraste a Workbench (`"1234"`, `""`, etc.).
5. **Ejecutar la app:**
    - Corre `cl.duoc.cacique.Launcher` desde IntelliJ (con JDK 21) o por consola con:
      ```bash
      mvn clean javafx:run
      ```