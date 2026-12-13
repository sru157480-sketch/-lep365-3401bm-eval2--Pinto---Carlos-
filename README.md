# LEP365 — Unidad 2: Reportes de la biblioteca

Capa de reportes construida sobre el CRUD de la Unidad 1. El proyecto administra materiales bibliográficos (libros y revistas), carga el dataset fijo de la evaluación y genera los seis reportes obligatorios con Streams y Collectors.

## Datos del estudiante

- **Nombre completo:** Carlos Sair Pinto Páez
- **Cédula:** 32135266
- **Materia:** LEP365 — Lenguaje de Programación III
- **Sección:** 3401BM Remedial
- **Evaluación:** Unidad 2 — Reportes de la biblioteca

## Video

- **Enlace del video:** *(https://youtu.be/y9u_yV6ClSY)*

## Requisitos

- **Java 23 o superior.** El proyecto usa `record`, `Stream`, `Optional` y `toList()`; no compila con Java 8.
- **Codificación UTF-8.** El código incluye la `ñ` en el identificador `porTipoYAño`; compila siempre con `-encoding UTF8`.
- Sin librerías externas. Las pruebas usan un runner propio con aserciones.

## Compilar y ejecutar

Desde la carpeta del proyecto:

```powershell
javac -encoding UTF8 -d out *.java
java -cp out Main
```

Para ejecutar las pruebas:

```powershell
java -cp out Pruebas
```

El runner imprime `OK` o `FALLA` por cada prueba y termina con código de salida `1` si alguna falla.

## Configuración del IDE (IntelliJ IDEA)

El proyecto necesita un **JDK 23 o superior**. Si IntelliJ lo abre con un SDK antiguo (por ejemplo, Java 9), los `record`, `Stream`, `Optional` y `toList()` aparecerán en rojo aunque el código sea correcto. Esto es un problema de configuración del IDE, no del código.

1. Abre `File > Project Structure…` (`Ctrl+Alt+Shift+S`).
2. Entra a `Project Settings > Project`.
3. En **SDK**, elige **Add SDK > JDK…** y selecciona un JDK 23+ instalado en tu equipo.
   - Si usas el JDK incluido de IntelliJ, en Windows suele estar en una ruta como:
     ```
     C:\Program Files\JetBrains\IntelliJ IDEA <versión>\jbr
     ```
     Esa ruta es solo un ejemplo: usa la de tu propia instalación.
4. En **Language level**, elige **SDK default** o **23+**.
5. Pulsa `Apply` y luego `OK`.
6. Ve a `Build > Rebuild Project`.

Si `javac -version` en la terminal muestra Java 8, apunta la terminal a tu JDK 23+ antes de compilar:

```powershell
$env:JAVA_HOME = "C:\ruta\a\tu\jdk-23"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
javac -version
```

En el equipo donde se desarrolló este proyecto se usó el JDK incluido de IntelliJ (Java 25), pero cualquier JDK 23+ sirve.

## Dataset

El programa arranca con el dataset fijo de la evaluación:

- **15 materiales:** 10 libros (`LIB-001` a `LIB-010`) y 5 revistas (`REV-001` a `REV-005`).
- **9 préstamos históricos** con cédula, usuario, código de material y fecha.
- El estado actual de cada libro está definido en el dataset: 3 prestados (`LIB-001`, `LIB-003`, `LIB-006`) y 7 disponibles. Las revistas no son prestables.

Los datos se cargan en `Datos.java` mediante `Datos.biblioteca()`.

## Diseño

### Colecciones y genéricos

- `Biblioteca` usa `List<Material> materiales` y `List<Prestamo> prestamos` (no arreglos).
- `Reportes` recibe esas listas y trabaja con `Map` para los reportes agrupados.
- Los tipos son genéricos y seguros: no hay casts inseguros ni `Object`.

### Streams y Collectors

Toda la lógica de `Reportes.java` está implementada con Streams; **no hay `for`, `while` ni `if/else`** dentro de sus métodos:

- `filter`, `map`, `sorted`, `limit`, `count`, `max`, `sum` y `toList()`.
- `Collectors.groupingBy`, `Collectors.counting`, `Collectors.averagingInt` y `Collectors.joining`.
- `Collectors.groupingBy` con `TreeMap::new` para que las claves del promedio por década queden ordenadas.
- Comparadores encadenados: cantidad descendente y, en empate, nombre ascendente.
- `Optional` en `Biblioteca.buscar(...)` y en `Reportes.masLargo()`.
- `buscar` normaliza el texto con `Normalizer`, por lo que ignora mayúsculas y tildes: `garcía`, `garcia` y `GARCÍA` encuentran los mismos libros.

### Records

- `Prestamo(int cedula, String usuario, String codigoMaterial, LocalDate fecha)`
- `AutorConteo(String autor, long cantidad)`
- `ResumenDisponibilidad(long disponibles, long prestados, long noPrestables, double porcentajePrestados)`
- `UsuarioConteo(String usuario, long cantidad)`

### Herencia, abstracción e interfaz

- `Material` es abstracta y define `codigo`, `titulo`, `año`, `paginas`, getters/setters y los métodos abstractos `tipo()` y `ficha()`.
- `Libro extends Material implements Prestable`; `Revista extends Material`.
- `Prestable` define `prestar()`, `devolver()` y `estaDisponible()`.
- El polimorfismo se usa al recorrer `List<Material>` y llamar `ficha()`/`tipo()`, y al comprobar `material instanceof Prestable` para préstamos y para el resumen de disponibilidad.
- Encapsulamiento: todos los atributos son `private`; el estado de préstamo de un libro solo cambia mediante `prestar()`/`devolver()`.

### Estructura

- `Material.java` — clase abstracta base.
- `Libro.java` — libro, implementa `Prestable`.
- `Revista.java` — revista, no prestable.
- `Prestable.java` — interfaz de préstamo.
- `Prestamo.java`, `AutorConteo.java`, `ResumenDisponibilidad.java`, `UsuarioConteo.java` — records.
- `Biblioteca.java` — CRUD sobre `List` y búsqueda con `Optional`.
- `Datos.java` — carga del dataset fijo.
- `Reportes.java` — reportes con Streams y Collectors.
- `Main.java` — menú, entrada por consola e impresión.
- `Pruebas.java` — runner de pruebas con aserciones.

## Reportes y resultados esperados

| Reporte | Resultado esperado con el dataset |
|---|---|
| `porTipoYAño("Libro", 1960, 1989)` | 7 libros, ordenados por título |
| `topAutores(3)` | Gabriel García Márquez (3), Isabel Allende (2), Jorge Luis Borges (2) |
| `promedioPaginasPorDecada()` | 1940: 160.0; 1950: 320.0; 1960: 437.0; 1980: 320.25; 2020: 92.0 |
| `resumenDisponibilidad()` | disponibles 7, prestados 3, no prestables 5, 30.0 % prestados |
| `buscar("garcía")` | 3 libros (también con `garcia` o `GARCÍA`) |
| `masLargo()` | Rayuela (600 páginas) |
| `totalPaginas()` | 3692 |
| `topUsuarios(2)` | Luis (3), Marta (3) |

El reporte opcional `exportarReporte()` devuelve el catálogo en texto, una línea por material, usando `Collectors.joining`.

> `porTipoYAnio(...)` se conserva como alias con la firma exacta del enunciado y delega en `porTipoYAño(...)`. El menú y las pruebas principales usan `porTipoYAño`.

## Pruebas

El runner `Pruebas.java` verifica valores concretos con el dataset fijo. Si un resultado cambia, la prueba correspondiente falla y el proceso termina con código `1`.

| N° | Prueba | Resultado esperado | Resultado |
|---:|---|---|---|
| 1 | `porTipoYAño` filtra, ordena y no distingue mayúsculas | 7 libros entre 1960 y 1989 en orden por título; 5 revistas entre 2020 y 2024 | OK |
| 2 | `topAutores(3)` cuenta y desempata | García Márquez 3; Allende 2; Borges 2 | OK |
| 3 | `promedioPaginasPorDecada()` agrupa y promedia | 1940: 160.0; 1950: 320.0; 1960: 437.0; 1980: 320.25; 2020: 92.0 (claves ordenadas) | OK |
| 4 | `resumenDisponibilidad()` distingue estados | 7 disponibles, 3 prestados, 5 no prestables, 30.0 % | OK |
| 5 | `buscar("garcía")`, `buscar("garcia")`, `buscar("GARCÍA")` y `buscar("borges")` | 3, 3, 3 y 2 coincidencias, respectivamente | OK |
| 6 | `masLargo()` | `Optional` con Rayuela (600 páginas) | OK |
| 7 | `totalPaginas()` | 3692 | OK |
| 8 | `topUsuarios(2)` cuenta y desempata | Luis 3; Marta 3 | OK |
| 9 | `exportarReporte()` | 15 líneas, incluye `LIB-001` y `REV-005` | OK |
| 10 | Casos vacíos | `masLargo()` vacío; `buscar` y `porTipoYAño` devuelven listas vacías; `totalPaginas()` = 0 | OK |

Salida del runner:

```text
Pruebas ejecutadas: 10 | Correctas: 10 | Fallidas: 0
```

## Menú

```text
==== BIBLIOTECA LEP365 | UNIDAD 2 ====
1. Registrar material
2. Listar materiales
3. Buscar por código
4. Actualizar material
5. Eliminar material
6. Prestar material
7. Devolver material
8. Reportes
0. Salir
```

El submenú **8. Reportes** permite ejecutar los seis reportes obligatorios, los dos opcionales (`topUsuarios` y `exportarReporte`) y volver al menú principal.
