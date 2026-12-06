# Informe de auditoría y refactorización – Proyecto POO S4 (Reproductor)

Proyecto: reproductor y administrador de un catálogo musical (Java 21, NetBeans/Ant, Swing, archivos binarios).
Referencias: rúbrica ISW-S4-2026B y observaciones manuscritas de la profesora («mejorar diseño en botones», «uso de expresiones lambda → invokeLater», «uso de estructuras Map, ArrayList», «uso de hilos – método synchronized»).

---

## 1. Auditoría inicial

### Estado de Git
El `.zip` recibido **no contenía carpeta `.git`**, por lo que no fue posible revisar cambios locales sin confirmar. Se trabajó sobre una **copia independiente**; el original quedó intacto. No se hizo ningún commit ni push a GitHub.

### Problemas detectados

| Problema | Clases afectadas | Rubro / observación |
|---|---|---|
| Expresiones lambda (`() ->`, `e ->`) y referencias a métodos (`this::metodo`, `Cancion::getTitulo`) | Main, VentanaBiblioteca, VentanaAdministrarCanciones, VentanaCatalogo, VentanaListas, VentanaDetalleCancion, VentanaLogin, ReproductorMp3, ServicioListas, ControlCanciones | Observación «lambda → invokeLater» |
| `switch` con flecha (`case "X" -> ...`) | ValidadorCanciones, VentanaBiblioteca | Legibilidad académica |
| `ArrayList`, `List`, `Map`, `HashMap`, `LinkedHashMap`, `HashSet`, `Set`, `TreeSet`, `Comparator`, `stream().anyMatch` | ControlCanciones, ListaReproduccion, ServicioCatalogo, ServicioListas, CatalogoDemostracion, RepositorioBinario, RepositorioListas, VentanaAdministrarCanciones, VentanaBiblioteca, VentanaCatalogo, VentanaListas | Observación «Map, ArrayList» |
| `Thread`, bloques y métodos `synchronized`, `javax.swing.Timer` de progreso, `ProcessBuilder` + PowerShell, `Consumer` | ReproductorMp3, ServicioCatalogo, ServicioListas, VentanaBiblioteca | Observación «hilos – synchronized» |
| Reproducción de audio (play/pausa/adelantar, barra de avance) | ReproductorMp3, VentanaBiblioteca, VentanaListas, VentanaDetalleCancion | No es requisito |
| GUI con lógica: validaciones duplicadas y expresiones regulares en la ventana, búsquedas/agrupación/ordenamiento en la ventana, ventana que crea `GeneradorPDF` directamente | VentanaAdministrarCanciones, VentanaBiblioteca, VentanaCatalogo, VentanaDetalleCancion | Estructura GUI / Control |
| Control dependía de Swing (`JFrame` en ServicioCatalogo, ServicioListas; `SwingUtilities` en ReproductorMp3) | ServicioCatalogo, ServicioListas, ReproductorMp3 | Estructura |
| **Error de datos:** al eliminar o cambiar la carátula de una canción se borraba la portada aunque otras canciones del mismo álbum la usaran (todas las canciones importadas comparten `caratulas\importadas\...\portada.jpg`) | ServicioCatalogo | Integridad de datos |
| Al eliminar una canción no se limpiaban sus claves en las listas (quedaba solo como botón manual) | ServicioCatalogo / ServicioListas | CRUD, registros huérfanos |
| Rutas guardadas con `\` (Windows) no se resolvían en otros sistemas | GestorCaratulas, GestorAudios, ventanas | Portabilidad |
| `DatosCancion` con atributos públicos | DatosCancion | Encapsulamiento |
| Doble mensaje al guardar: la ventana pasaba su `JFrame` a `ArchivosBinarios.jar`, que mostraba «Archivo guardado exitosamente» además del mensaje propio | RepositorioBinario, RepositorioListas | Mensajes |
| `ServicioCatalogo.cargarCincuentaEjemplos()` no está conectado a ninguna ventana (ya era así) | ServicioCatalogo, CatalogoDemostracion | Código sin uso desde la GUI |

---

## 2. Cambios realizados

### Clases eliminadas
- `Control/ReproductorMp3.java` (proceso PowerShell, hilo lector, `synchronized`, `Consumer`). Ya no la usa ninguna clase.

### Clases nuevas (cada una con una responsabilidad justificada)
| Clase | Paquete | Responsabilidad |
|---|---|---|
| `GrupoCanciones` | Control | Agrupación de canciones por álbum o artista (reemplaza el `Map<String, ArrayList<Cancion>>` de la Biblioteca). |
| `Estilo` | GUI | Colores, fuentes, campos, tablas, combos, barras y mensajes emergentes uniformes. |
| `BotonRedondeado` | GUI | Botón con esquinas redondeadas, icono y colores por tipo (primario, secundario, peligro, menú) con cambio al pasar el mouse. Atiende «mejorar diseño en botones». |
| `Icono` | GUI | Iconos dibujados con Java2D para etiquetas y botones (sin archivos externos). |
| `PanelFondo` | GUI | Fondo con degradado y tarjetas redondeadas. |
| `Portada` | GUI | Muestra carátulas con esquinas redondeadas (antes era clase interna de la Biblioteca). |

### Clases modificadas
- **Main:** sin lambda ni `invokeLater`; solo `new VentanaLogin()`.
- **Cancion:** solo se agregaron `getDuracionTexto()` y `tieneAudio()`. No cambiaron campos ni `serialVersionUID`.
- **DatosCancion:** atributos privados, constructor, getters y `comoArreglo()`.
- **ControlCanciones:** `Cancion[]`; agregar/eliminar creando un arreglo nuevo y copiando; búsqueda secuencial; **ordenamiento por inserción** por título.
- **ListaReproduccion:** `String[] claves`; agregar/quitar con copia de arreglos; `readObject` compatible con el formato anterior (ver sección 6).
- **ValidadorCanciones:** único lugar con reglas; `switch` tradicional; constantes `CAMPOS`, `ETIQUETAS`, `MAXIMOS`; `validarTodos`, `esEscrituraPermitida`, `limpiarEspacios`, manejo de `NumberFormatException`.
- **ServicioCatalogo:** sin `synchronized` ni `JFrame`; arreglos; permisos en cada operación de escritura; filtros, búsquedas, lista de artistas/álbumes sin repetir (ordenamiento burbuja), agrupación; coordina carátulas, audio y PDF; borra un archivo solo si ninguna canción lo usa; al eliminar, limpia la clave en las listas.
- **ServicioListas:** sin `synchronized`, `stream`, `Comparator` ni `JFrame`; `ListaReproduccion[]`; ordenamiento por selección; se agregó `renombrar` (actualización de listas).
- **CatalogoDemostracion:** devuelve `Cancion[]`.
- **RepositorioBinario / RepositorioListas:** trabajan con arreglos; escritura con temporal + comprobación + reemplazo; migración automática de listas antiguas con respaldo.
- **GestorCaratulas / GestorAudios:** método `resolver()` que acepta rutas con `\` o `/`; mensajes en español; el MP3 queda como dato opcional.
- **GeneradorPDF:** diseño nuevo (sección 7) y `abrirConSistema()` para ver o imprimir.
- **Ventanas (las 6):** solo construyen componentes, capturan datos, muestran resultados y llaman a Control. Eventos con clases anónimas (`ActionListener`, `MouseAdapter`, `DocumentListener`, `ListSelectionListener`, `FocusAdapter`). Se retiraron todos los controles de reproducción.

### Responsabilidad final de cada paquete
- **GUI:** ventanas, componentes, colores, fuentes, iconos, tablas, mensajes emergentes y `JFileChooser`. No importa ninguna clase del paquete `Archivos`.
- **Control:** modelo (`Cancion`, `ListaReproduccion`, `GrupoCanciones`, `Usuario`, `Rol`, `Sesion`), reglas de validación, permisos, CRUD, búsquedas, filtros, ordenamientos y coordinación de archivos y PDF. No importa `javax.swing` ni `java.awt`.
- **Archivos:** lectura/escritura de `catalogo.dat` y `listas.dat` (con `ArchivosBinarios.jar`), copias de carátulas y MP3, carátulas de demostración y creación de PDF.

Dependencias comprobadas con búsqueda: GUI → Control → Archivos; ningún import de GUI en Control o Archivos y ningún import de Archivos en GUI.

---

## 3. Cumplimiento de la rúbrica

| Criterio | Dónde se implementó | Cómo se comprobó |
|---|---|---|
| Fuente, color, tamaño, iconos en etiquetas y botones | `Estilo`, `Icono`, `BotonRedondeado`; todas las ventanas | Capturas de las 6 ventanas en pantalla virtual |
| Fondo con colores sólidos o degradados | `PanelFondo` (degradado + tarjetas) | Capturas |
| Información en tablas y áreas de texto con formato | `Estilo.tabla` (filas alternadas, encabezado, selección); duración `m:ss` | Capturas |
| Organización de objetos (paneles, contenedores) | Tarjetas de filtros, datos, carátula, menú lateral; Administración desplazable en pantallas pequeñas | Capturas |
| Navegación entre módulos | Catálogo → Detalle / Listas / Biblioteca / Administrar / Cerrar sesión; Biblioteca → Listas / Volver | Prueba de interfaz automatizada |
| Interfaces por código Java (una clase por módulo) | 6 ventanas sin archivos `.form` | Revisión de `src/GUI` |
| Validaciones por tipo de dato | `ValidadorCanciones` + `ServicioCatalogo.validarCampo` | 23 pruebas de validación correctas |
| Mensajes emergentes | `Estilo.informar/advertir/error/confirmar/mostrarExcepcion` | Capturas de aviso y confirmación |
| Paquete GUI solo interfaz | `src/GUI` | Búsqueda de imports |
| Paquete Control con la funcionalidad | `src/Control` | Búsqueda de imports |
| Paquete Archivos (binarios, PDF, arreglos) | `src/Archivos` | Pruebas de persistencia y PDF |
| Create | `ServicioCatalogo.agregar`, `ServicioListas.crear/agregarCancion` | Pruebas |
| Read | `buscar`, `filtrar`, `listar`, Detalle, Biblioteca | Pruebas y capturas |
| Update | `ServicioCatalogo.modificar`, `ServicioListas.renombrar/quitarCancion` | Pruebas |
| Delete | `ServicioCatalogo.eliminar` (con confirmación y limpieza de listas), `ServicioListas.eliminar` | Pruebas |
| Control de acceso | `comprobarAdministrador()` / `exigirAdministrador()` en Control + botones ocultos | 5 pruebas con usuario común lanzan `SecurityException` |
| PDF: letras, fondo, imágenes, distribución | `GeneradorPDF` | Se generaron y revisaron visualmente PDF de 1 y de 5 páginas |

---

## 4. Estructuras prohibidas (búsqueda final en `src`)

| Búsqueda | Resultado |
|---|---|
| `->` (lambdas o `switch` con flecha) | 0 |
| `::` (referencias a métodos) | 0 |
| `ArrayList`, `LinkedList`, `List`, `Set`, `Map`, `HashMap`, `HashSet`, `LinkedHashMap`, `TreeMap`, `TreeSet`, `Collection`, `Comparator`, `stream()` | 0 |
| `import java.util` | 0 |
| `synchronized`, `Thread`, `SwingWorker`, `ExecutorService`, `javax.swing.Timer`, `invokeLater` | 0 |
| `ProcessBuilder`, `ReproductorMp3`, `Consumer`, `Runnable` | 0 |
| `Stream` | Solo flujos de entrada y salida de archivos (`ObjectInputStream`, `OutputStream`), que no son Streams de colecciones |

Única excepción, documentada: en `ListaReproduccion.readObject` hay un `for` sobre `Iterable`. Sirve **solo para leer archivos `listas.dat` creados por la versión anterior**, que guardaban una colección. Cada clave se copia al arreglo y el archivo se reescribe en el formato nuevo.

---

## 5. Pruebas

Compilación limpia: `ant clean jar` con JDK 21 → **BUILD SUCCESSFUL**, sin errores.
Las pruebas se ejecutaron sobre **copias** del proyecto, nunca sobre los datos entregados.

| # | Prueba | Resultado |
|---|---|---|
| 1 | Inicio de sesión como administrador | Pasó |
| 2 | Inicio de sesión como usuario común; credenciales incorrectas y campos vacíos rechazados | Pasó |
| 3 | Consulta del catálogo existente (50 canciones), orden, filtros por artista, álbum y texto, agrupación | Pasó |
| 4 | Registro de canción (limpieza de espacios, copia de carátula, clave duplicada rechazada) | Pasó |
| 5 | Búsqueda por clave (sin distinguir mayúsculas; sin resultados) | Pasó |
| 6 | Modificación sin duplicar registros y conservando la clave | Pasó |
| 7 | Eliminación con limpieza de listas; la portada compartida del álbum no se borra | Pasó |
| 8 | Validaciones: vacíos, caracteres, longitudes, año, duración, imagen inexistente, pequeña o falsa, MP3 inválido, duplicados | Pasó (23 casos) |
| 9 | Restricciones de acceso llamando directamente a Control como usuario común | Pasó (5 casos) |
| 10–11 | Listas: crear, duplicado, nombre vacío, agregar, repetida, quitar, renombrar, eliminar | Pasó |
| 12/14 | Persistencia: nuevas instancias vuelven a leer los `.dat` y conservan los cambios | Pasó |
| 13 | Generación de PDF (1 página y 5 páginas) y revisión visual | Pasó |
| — | Migración de un `listas.dat` del formato anterior (con `ArrayList`) | Pasó: se crea respaldo, se reescribe sin `ArrayList` y se relee bien |
| — | Error de escritura simulado (carpeta `datos` bloqueada) | Pasó: mensaje controlado, `catalogo.dat` intacto byte por byte y memoria sin cambios |
| — | Interfaz: login, catálogo, filtros, detalle, administración, aviso de validación, confirmación de eliminar, biblioteca, listas y vista de usuario común | Pasó (17 capturas en pantalla virtual) |
| — | Ejecución de `java -jar dist/Reproductor.jar` | Abre sin errores |

Total automatizado: **71 de 71 comprobaciones correctas.**

**No fue posible probar:** abrir e imprimir el PDF con la aplicación del sistema (`Ver PDF` / `Imprimir PDF`), porque el entorno de pruebas no tiene visor ni impresora. La generación del archivo sí se verificó. Tampoco se probó dentro del IDE NetBeans ni en Windows; se usó el mismo `build.xml` con Ant. Conviene una prueba manual final en el equipo de la exposición.

---

## 6. Persistencia y compatibilidad

- **Respaldo previo:** `datos/respaldos_refactorizacion_20261206/` contiene copias idénticas (SHA-256 verificado) de `catalogo.dat` y `listas.dat`. El respaldo anterior `datos/respaldos_importacion_50/` se conservó.
- **Datos entregados sin cambios:** `catalogo.dat` y `listas.dat` del proyecto tienen exactamente los mismos bytes que los originales.
- **catalogo.dat:** se sigue guardando un `Cancion[]` con `poo.Archivos.guarda(...)`. La clase `Cancion` conserva nombre, campos y `serialVersionUID = 1L`, así que el archivo existente se lee sin migración.
- **listas.dat:** el campo `ArrayList<String> clavesCanciones` cambió a `String[] claves`. Para no perder datos:
  - El nombre y `serialVersionUID` de la clase no cambiaron.
  - `readObject()` reconoce los dos formatos.
  - Si se detecta el formato anterior, `RepositorioListas` copia el archivo a `datos/respaldos_migracion/listas_formato_anterior_<fecha>.dat` y lo reescribe en el formato de arreglos.
  - El `listas.dat` entregado tiene 0 listas, así que no requiere migración. La migración se probó con un archivo antiguo de 3 listas.
- **Escritura segura:** temporal → relectura y comparación → reemplazo atómico. Si algo falla, el original no se toca y la memoria tampoco cambia.
- **Mensaje de la biblioteca:** se pasa `null` como ventana a `ArchivosBinarios.jar`. Con eso la biblioteca escribe su aviso en consola y no muestra un segundo cuadro; el mensaje al usuario lo da la ventana.

---

## 7. PDF

- Fondo claro en toda la hoja, franja lateral de color y pie con clave, fecha y número de página.
- Encabezado con **degradado** (oscuro a violeta) que contiene título (26 pt, blanco), artista y álbum.
- Ficha en dos columnas: carátula (168 pt, borde blanco) y tabla de datos con filas alternadas.
- Sección «LETRA DE LA CANCIÓN» con subrayado de color; las etiquetas como `[CHORUS]` o `[Verse 1]` se resaltan.
- Las letras largas continúan en las páginas siguientes, debajo de un encabezado pequeño, sin cortes ni encimados (probado con 5 páginas).
- Solo usa datos reales de la canción; si falta la carátula lo indica.
- Flujo: ventana → `ServicioCatalogo.generarPDF/abrirPDF` → `GeneradorPDF`.

---

## 8. Instrucciones de ejecución (NetBeans)

1. Descomprimir y abrir con *File → Open Project* la carpeta `Reproductor`.
2. Verificar en *Properties → Libraries* el JDK 21 y los tres `.jar` de `lib/`.
3. *Clean and Build* y después *Run* (clase principal `Main.Main`).
4. Iniciar sesión con las cuentas de demostración existentes (no se cambiaron).
5. El directorio de trabajo debe ser la carpeta del proyecto (así lo configura NetBeans) para encontrar `datos/`, `caratulas/` y `letras/`.

Sin IDE: `java -jar dist/Reproductor.jar`, ejecutado desde la carpeta del proyecto.

---

## 9. Pendientes (honestamente)

- **Letras:** 49 de 50 canciones tienen el texto «Letra pendiente…». Es un dato, no un error; no se inventaron letras. Se pueden capturar desde Administrar → Modificar.
- **Ver/Imprimir PDF:** no se probaron por falta de visor e impresora (ver sección 5).
- **Prueba en Windows/NetBeans:** pendiente de hacer manualmente; la compilación con Ant es equivalente.
- **`cargarCincuentaEjemplos()`:** sigue sin botón en la interfaz, igual que en la versión original. Se conservó, adaptado a arreglos. Si la profesora pregunta, se puede quitar junto con `CatalogoDemostracion` y `CaratulasDemostracion`.
- **`dist/`:** se regeneró con Ant (jar con `Class-Path` y `dist/lib` original). NetBeans lo volverá a generar con *Clean and Build*.

---

# Guía para la exposición

### 1. Introducción y propósito
Sistema de escritorio para **administrar y consultar un catálogo musical**: canciones con carátula y letra, listas, búsqueda y exportación a PDF. Hay dos tipos de usuario.

### 2. Qué ofrece
Inicio de sesión · catálogo con filtros · detalle con carátula y letra · PDF (guardar, ver, imprimir) · biblioteca visual por álbum o artista · listas de canciones · administración (CRUD) solo para el administrador.

### 3. Alcances y delimitaciones
- **Sí:** CRUD de canciones y listas, validaciones, control de acceso, archivos binarios, PDF.
- **No:** reproducción de audio. No es requisito, y se retiró porque necesitaba hilos y procesos externos. El MP3 se guarda solo como dato opcional.
- **Sin base de datos:** todo se guarda en `datos/*.dat`.

### 4. Estructura (GUI → Control → Archivos)
```
GUI (ventanas)  ──llama──▶  Control (reglas, permisos, CRUD)  ──usa──▶  Archivos (.dat, PDF, imágenes)
     ▲                                   │
     └──────── datos (Cancion[]) ◀───────┘
```
Ejemplo real al guardar una canción:
1. `VentanaAdministrarCanciones.guardar()` arma un `DatosCancion` con los textos del formulario y llama a `servicio.agregar(datos)`.
2. `ServicioCatalogo.agregar()` verifica el permiso (`comprobarAdministrador`), valida (`validador.convertir`), revisa la clave duplicada, copia la carátula (`GestorCaratulas.preparar`) y llama a `repositorio.guardarCatalogo(arreglo)`.
3. `RepositorioBinario.guardarCatalogo()` escribe con `poo.Archivos.guarda`, comprueba el temporal y reemplaza `catalogo.dat`.

Ejemplo real al mostrar: `VentanaCatalogo.aplicarFiltros()` → `servicio.filtrar(artista, album, texto)` devuelve un `Cancion[]` → la ventana llena la tabla.

### 5. CRUD
- **Agregar:** `agregar()` en Control; si la clave existe, se rechaza.
- **Consultar:** `buscar(clave)` (búsqueda secuencial), `filtrar`, Detalle.
- **Modificar:** `modificar()`; la clave no se puede editar, así que la canción conserva su identidad.
- **Eliminar:** confirmación → `eliminar()` → guarda el catálogo y quita la clave de todas las listas.

### 6. Arreglos y matrices
- `Cancion[]` en `ControlCanciones`. Para agregar se crea un arreglo con una posición más, se copian los elementos y se agrega el nuevo. Para eliminar se copia todo excepto la posición borrada.
- Algoritmos de ordenamiento: inserción (canciones por título), burbuja (artistas y álbumes), selección (listas).
- `String[]` de claves en `ListaReproduccion`.
- Matrices: `String[][] datos` (etiqueta/valor) en el PDF y en Detalle; `TITULOS[10][5]` en `CatalogoDemostracion`.
- Arreglos paralelos en la ventana de administración (campo i ↔ aviso i ↔ `ValidadorCanciones.CAMPOS[i]`).

### 7. Archivos binarios
- Se serializa el arreglo completo con `ArchivosBinarios.jar`.
- Se escribe primero un temporal, se relee y se compara, y solo entonces se reemplaza el archivo. Si falla, el archivo bueno no se pierde.
- Hay respaldos y una migración para las listas del formato anterior.

### 8. Validaciones y control de acceso
- Las reglas están en `ValidadorCanciones` (Control).
- La ventana solo pregunta y pinta el borde rojo con el mensaje.
- Los caracteres inválidos en Clave, Año y Duración se bloquean mientras se escribe; la regla también vive en Control.
- Permisos: el botón se oculta **y además** `ServicioCatalogo`/`ServicioListas` lanzan `SecurityException` si un usuario común intenta escribir.

### 9. PDF
`GeneradorPDF` (iText 5.4.1): encabezado con degradado, ficha con carátula y tabla, letra con secciones resaltadas, pie con número de página y varias páginas sin cortes. La ventana solo elige el destino; Control coordina.

### 10. Conclusiones
- Se atendieron las cuatro observaciones: diseño de botones, sin lambdas ni `invokeLater`, sin `Map`/`ArrayList`, sin hilos ni `synchronized`.
- Los paquetes quedaron separados por responsabilidad.
- Se conservaron los 50 registros y se corrigieron dos fallas de integridad: portadas compartidas borradas y referencias huérfanas en listas.
