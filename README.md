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