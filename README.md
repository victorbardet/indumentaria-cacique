# Tienda Oficial y Estampado "Indumentaria del Cacique" (JavaFX + Repository + MySQL)

Aplicación JavaFX (FXML) para gestionar pedidos de estampado de camisetas, con arquitectura MVC y persistencia
en MySQL mediante el patrón DAO/Repository: `CamisetaDAO` (contrato) → `CamisetaDAOImpl` (JDBC) → `CamisetaRepository`
(centraliza las operaciones). El controlador solo habla con el Repository.

## Requisitos
JDK 21, IntelliJ IDEA, Maven, XAMPP con MySQL activo (puerto 3306), MySQL Workbench o phpMyAdmin.

## Puesta en marcha
1. Iniciar MySQL en XAMPP.
2. Ejecutar `scripts/cacique_mysql.sql` (**incluye DROP DATABASE IF EXISTS cacique**: borra datos anteriores).
3. Abrir el proyecto como Maven en IntelliJ, configurar JDK 21 y recargar Maven.
4. Ajustar URL / USUARIO / CLAVE en `conexion/ConexionBD.java` (demo: root, clave vacía).
   Modelo entidad-relación: `docs/MER.svg` (fuente Mermaid en `docs/MER.md`).
5. Ejecutar `cl.duoc.cacique.Launcher` o `mvn clean javafx:run`.

## Estructura
- `Launcher`, `App`: arranque y carga del FXML. `App` es el único lugar que construye `new CamisetaRepository(new CamisetaDAOImpl())` y lo inyecta al `MainController` con una fábrica de controladores
- `model/`: `Camiseta` (abstracta, implementa `Estampable`), `Titular`, `Alternativa`, `EdicionEspecial`, `Hincha` (con lista de camisetas), enums `Talla`, `TipoCamiseta`, `EstadoPedido`
- `exception/ReglaNegocioException`: errores de reglas de negocio
- `util/Validador`: RUT (módulo 11), nombre, teléfono, rangos (sobrecargado para números y textos)
- `dao/CamisetaDAO` (interfaz) y `dao/CamisetaDAOImpl` (JDBC + PreparedStatement)
- `repository/CamisetaRepository`: colección de camisetas, reglas R1/R2/R3; recibe el DAO por constructor y usa solo la interfaz `CamisetaDAO` (no conoce la clase concreta)
- `controller/MainController` (vista principal) y `controller/FormularioController` (vista secundaria)
- `conexion/ConexionBD`: obtener y cerrar conexiones
- `view/main-view.fxml`, `view/formulario-view.fxml`, `view/estilos.css`
- `scripts/cacique_mysql.sql`: esquema en 3FN (`hincha`, `camiseta` y una tabla 1:1 por subtipo: `titular`, `alternativa`, `especial`). El precio del servicio no se almacena: se calcula con `calcularServicio()`

## Cómo se cumple cada requisito
| Requisito | Dónde |
|---|---|
| C1 Entidad principal y atributos por tipo | `Camiseta` + 3 subclases, validadas en setters |
| C2 Cálculo de servicio | `calcularServicio()` en cada subclase (polimorfismo) |
| C3 Comportamiento común | Interfaz `Estampable` (`calcularServicio`, `describirPersonalizacion`) implementada por `Camiseta` |
| C4 Cliente | `Hincha` + `Validador` (RUT válido, teléfono 9 dígitos) |
| C5 Identificador | Patrón regex por subclase: `LLLLNN`/`LLNNNN` (Titular, Alternativa), `LLLNN` (Especial); único en BD |
| C6 Flujo de estados | `EstadoPedido.siguiente()` y botón "Avanzar estado" |
| RF1/RF4 Vista secundaria | `formulario-view.fxml` + `FormularioController`; el identificador no es editable al editar |
| Nuevos pedidos desde el formulario | Botón "Guardar y agregar otra": registra y deja el formulario limpio conservando al cliente (respeta R2/R3) |
| RF3 + I3 Búsqueda en tiempo real y filtro por tipo | `FilteredList`/`SortedList` en `MainController`; `Camiseta.coincide(...)` |
| I2 / I4 Fila por estado e indicadores | `setRowFactory` + `estilos.css`; `lblIndicadores` |
| R1 Estado y entregadas | `CamisetaRepository.avanzarEstado/actualizar/eliminar`; los botones Editar/Eliminar/Avanzar se deshabilitan si no hay una camiseta activa seleccionada |
| R2 Máx. 3 camisetas por cliente | `onRegistrar` + `contarPorCliente` |
| R3 Máx. 10 Titular / 6 Alternativa / 3 Especial activas | `onRegistrar` + `contarActivasPorTipo` (activa = no "Entregada") |

## Supuestos
- R2 cuenta todas las camisetas registradas del cliente (cambiar en `MAX_CAMISETAS_POR_CLIENTE` o contar solo activas en `contarPorCliente`).
- Al editar no se puede cambiar el tipo ni el RUT; una camiseta "Entregada" no se edita.
- C3 (pendiente en el enunciado) se resolvió con la interfaz `Estampable`.
- Se implementaron R1, R2, R3 e I1 a I4. R4 (descuento) no se incluyó.

## Pruebas sugeridas
Registrar Titular/Alternativa/Especial, probar un 4.º pedido del mismo cliente, superar el límite de 3 Edición Especial,
editar, eliminar, avanzar estados hasta "Entregada" y verificar con:
`SELECT * FROM cacique.camiseta ORDER BY id;`

.
