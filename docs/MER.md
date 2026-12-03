# MER — Indumentaria del Cacique

![MER](MER.svg)

## Tablas

### HINCHA
- `rut` `VARCHAR2(10)` — PK
- `nombre` `VARCHAR2(100)`
- `telefono` `CHAR(9)`

### CAMISETA
- `id` `VARCHAR2(60)` — PK
- `identificador` `VARCHAR2(6)`
- `tipo` `VARCHAR2(12)`
- `talla` `VARCHAR2(2)`
- `anio` `DATE`
- `dorsal` `NUMBER(2,2)`
- `rut_hincha` `VARCHAR2(10)` — PK, FK → `HINCHA(rut)`
- `estado` `VARCHAR2(20)`

### TITULAR
- `id_camiseta` `VARCHAR2(8)` — PK, FK → `CAMISETA(id)`
- `parches` `VARCHAR2(10)`
- `tipografia` `VARCHAR2(20)`

### ALTERNATIVA
- `id_camiseta` `VARCHAR2(10)` — PK, FK → `CAMISETA(id)`
- `manga` `VARCHAR2(10)`
- `nombre_dorsal` `VARCHAR2(10)`

### ESPECIAL
- `id_camiseta` `VARCHAR2(10)` — PK, FK → `CAMISETA(id)`
- `serie` `VARCHAR2(10)`
- `caja` `VARCHAR2(10)`