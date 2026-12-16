# Diagrama Modelo Entidad-Relación (MER) - TecnoPC

## Diagrama Visual (Relación 1 a N)

```text
+-----------------------------------+          +---------------------------------------------+
|              CLIENTE              |          |                COMPONENTE_PC                |
+-----------------------------------+          +---------------------------------------------+
| PK | id_cliente   | INTEGER       | 1      N | PK | id             | TEXT (CPU-001/GPU-001)|
|    | nombre       | TEXT          |----------|    | tipo           | TEXT                  |
|    | correo       | TEXT (UNIQUE) |          |    | marca          | TEXT                  |
|    | telefono     | TEXT          |          |    | modelo         | TEXT                  |
+-----------------------------------+          |    | precio_base    | REAL                  |
                                               |    | estado         | TEXT                  |
                                               | FK | id_cliente     | INTEGER               |
                                               |    | nucleos        | INTEGER (Procesador)  |
                                               |    | frecuencia_ghz | REAL (Procesador)     |
                                               |    | memoria_vram   | INTEGER (GPU)         |
                                               |    | tipo_memoria   | TEXT (GPU)            |
|    | imagen         | BLOB                  |
                                               +---------------------------------------------+
```

## Cardinalidad y Reglas de Integridad
- **Cardinalidad (1:N):** Un `CLIENTE` puede estar asociado a uno o muchos `COMPONENTE_PC` (1 a N), mientras que cada `COMPONENTE_PC` pertenece obligatoriamente a un único `CLIENTE` mediante la clave foránea `id_cliente`.
- **Clave Primaria Inmutable:** `componente_pc.id` almacena el identificador único con formato estricto (`CPU-001`, `GPU-001`), no editable después del registro.

## Justificación de Tercera Forma Normal (3FN)
1. **Primera Forma Normal (1FN):** Todas las columnas contienen valores atómicos (indivisibles) y cada tabla posee una clave primaria definida (`id_cliente` y `id`).
2. **Segunda Forma Normal (2FN):** Ambas tablas tienen claves primarias simples de un solo atributo, eliminando cualquier posibilidad de dependencia funcional parcial.
3. **Tercera Forma Normal (3FN):** Los datos propios del cliente (`nombre`, `correo`, `telefono`) residen exclusivamente en la tabla `cliente` y no se repiten en `componente_pc`. De este modo, no existen dependencias transitivas entre atributos no clave.
