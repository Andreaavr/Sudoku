# Sudoku · patrón Memento (JavaFX)

Sudoku de escritorio en Java 21 + JavaFX 21. El patrón principal es **Memento**,
que da soporte a **deshacer/rehacer ilimitado** y a **guardar/cargar partidas**.
El diseño sigue los principios **SOLID**.

## Cómo ejecutarlo

Requisitos: JDK 21 y Maven (IntelliJ ya trae Maven integrado).

**Desde IntelliJ (lo más sencillo):** abre `ui/Launcher.java` y pulsa el ▶ verde
que aparece junto a `main`.

**Con Maven:** en el panel Maven, *Plugins → javafx → javafx:run*, o desde la terminal:

```bash
mvn javafx:run      # lanza la aplicación
mvn test            # ejecuta las pruebas unitarias (JUnit 5)
```

> No lances `SudokuApp` directamente con ▶: al extender de `Application`, Java da
> el error "JavaFX runtime components are missing". Para eso existe `Launcher`.

### Controles
- Al abrir, eliges el nivel (o cargas una partida guardada) y pasas al tablero.
- Ratón: pulsa una celda y luego un número del teclado inferior.
- Teclado: flechas para moverte, 1–9 para escribir, 0 / Retroceso / Supr para borrar.
- **Ctrl+Z** deshacer · **Ctrl+Y** rehacer (Cmd en macOS).
- Las celdas en conflicto se marcan en rojo. Al completar el tablero, se bloquea.

## Datos: puzzles reales

Los puzzles son **reales** y vienen del **Sudoku Exchange Puzzle Bank**
(https://github.com/grantm/sudoku-exchange-puzzle-bank), el banco que usa la web
https://sudokuexchange.com/. Es de **dominio público**: la licencia está incluida en el proyecto.

- El banco tiene unos 890.000 puzzles. El proyecto incluye **1.000 de cada categoría**,
  en `src/main/resources/com/sudoku/puzzles/`. Como van dentro del programa,
  funcionan sin conexión y desde cualquier directorio.
- La dificultad **no la estima el programa**: el banco clasificó cada puzzle con
  *Sukaku Explainer*, un analizador de técnicas de resolución:

| Nivel en el juego | Categoría del banco | Valoración |
|---|---|---|
| Fácil | easy | < 1.5 |
| Media | medium | < 2.5 |
| Difícil | hard | < 5.0 |
| Experto | diabolical | ≥ 5.0 |

- El banco no trae las soluciones: el programa las calcula con su resolvedor
  (backtracking con heurística MRV, menos de 100 ms incluso en "Experto").
- Las pruebas comprueban que hay 1.000 puzzles por nivel y que tienen solución única.

**Opcional:** si colocas en `data/sudoku.csv` un dataset de Kaggle (por ejemplo,
*"1 Million Sudoku Games"*: kaggle.com/datasets/bryanpark/sudoku), el juego lo usará en su lugar.
Si faltaran los archivos del banco, los puzzles se generarían automáticamente.

## El patrón Memento

| Rol | Clase | Qué hace |
|---|---|---|
| **Memento** (interfaz estrecha) | `memento/Memento` | Interfaz vacía y opaca: es lo único que ve el resto del programa |
| **Memento** (interfaz amplia) | `SudokuBoard.Snapshot` | Clase **privada** e inmutable con los valores y las celdas fijas |
| **Originator** | `SudokuBoard` (implementa `Originator`) | Crea mementos (`save`) y se restaura (`restore`). Rechaza mementos ajenos |
| **Caretaker** | `memento/History` | Decide **cuándo** guardar y restaurar: `backup()`, `undo()`, `redo()`. Nunca mira dentro |

- **Deshacer/rehacer:** antes de cada jugada, la fachada llama a `history.backup()`.
  El Caretaker pide el memento al Originator y lo apila.
- **Guardar partida:** también es un memento. Solo el Originator sabe convertirlo
  a texto (`MementoCodec`), así que el repositorio guarda una cadena opaca. Se usa un formato
  de texto con versión (`SUDOKU-MEMENTO v1`) en lugar de la serialización de Java,
  que es frágil ante cambios de clase e insegura con archivos ajenos.
- **Memoria:** `History` tiene un límite (500 pasos) y descarta los más antiguos.
- `History` depende de la interfaz `Originator`, no del tablero: sirve para cualquier objeto.

## Otros patrones (solo los imprescindibles)

| Patrón | Clases | Para qué |
|---|---|---|
| Fachada | `SudokuGame` (interfaz) / `DefaultSudokuGame` | Único punto de entrada para la interfaz gráfica |
| Builder | `DefaultSudokuGame.Builder` | Inyectar las dependencias con validación |
| Observador | `GameObserver`; `BoardGrid`, `ControlBar` y `GameView` | La interfaz se actualiza sola cuando cambia el juego |
| Estrategia | `SudokuRules` / `ClassicSudokuRules` | Reglas intercambiables (por ejemplo, un Sudoku diagonal) |
| Factory | `PuzzleSourceFactory` | Elegir el origen de puzzles (banco real, Kaggle o generador) sin `new` de clases concretas |
| Adaptador | `PuzzleBankAdapter` (adapta `SudokuExchangeReader`) y `KaggleCsvPuzzleAdapter` (adapta `KaggleCsvReader`) | Convertir formatos de datos externos en `PuzzleSource` |

**Patrones descartados y por qué:**
- **Estado:** solo habría dos estados (en juego / resuelto) y la única diferencia es si se aceptan
  jugadas. Basta con `isSolved()`; además, cada estado nuevo obligaría a modificar la fachada (OCP).
- La **dificultad** no es una Estrategia: es un dato (`record Difficulty`), no un comportamiento.
- **Mediador, Decorador, Plantilla y Abstract Factory** no resuelven ningún problema de
  este programa, así que añadirlos iría contra KISS/YAGNI.

## SOLID en el código

- **S** (responsabilidad única): `SudokuBoard` guarda el estado, `History` gestiona el historial,
  `ClassicSudokuRules` valida, `SudokuSolver` resuelve, `FileSaveGameRepository` lee y escribe archivos.
  En la interfaz, `GameTimer` cuenta el tiempo, `Navigator` cambia de pantalla
  y `SudokuApp` solo monta las piezas.
- **O** (abierto/cerrado): nuevas reglas, orígenes de puzzles, repositorios o niveles
  se añaden con clases u objetos nuevos, sin modificar los existentes.
- **L** (sustitución de Liskov): cualquier `Originator`, `PuzzleSource`, `SudokuRules` o
  `SaveGameRepository` es intercambiable. Las pruebas usan un `PuzzleSource` en lambda.
- **I** (segregación de interfaces): `ReadableBoard` (solo lectura) para reglas e interfaz;
  `Originator` y `MementoCodec` separados, porque el Caretaker no necesita codificar.
- **D** (inversión de dependencias): la interfaz gráfica depende de la interfaz `SudokuGame`.
  `History` depende de `Originator`, y la fachada de `PuzzleSource`, `SudokuRules` y
  `SaveGameRepository`. Las clases concretas solo aparecen en `SudokuApp`.

## Diagramas UML

### Patrón Memento

Sigue la estructura de [refactoring.guru](https://refactoring.guru/es/design-patterns/memento):
variante de **clases anidadas** (`Snapshot` es una clase privada dentro de `SudokuBoard`,
marcada con el recuadro rojo) combinada con la de **interfaz intermedia** (`History` solo
conoce la interfaz `Memento`). Las notas muestran qué hacen `backup()` y `undo()`.

![Diagrama UML del patrón Memento](docs/diagrama_uml_memento.png)

> Solo aparecen los miembros que intervienen en el patrón. El resto (por ejemplo
> `SudokuBoard.encode()` o `History.canUndo()`) está en el diagrama completo.

### Diagrama UML completo

Todas las clases del proyecto (38, contando las anidadas `DefaultSudokuGame.Builder` y
`SudokuBoard.Snapshot`) con sus atributos, métodos y 80 relaciones, generado a partir del código.

![Diagrama UML completo del proyecto](docs/diagrama_uml_completo.png)

Cómo leerlo:
- **Visibilidad:** `+` pública, `-` privada, `~` de paquete. Los miembros **subrayados** son `static`
  y los métodos en *cursiva* son abstractos (los de las interfaces).
- **Relaciones:** línea discontinua con triángulo = implementa; discontinua con flecha = depende de / crea;
  continua con flecha = asociación (atributo); rombo hueco = agregación; rombo relleno = composición.
- **Colores:** morado = Originator, verde = Memento, naranja = Caretaker.
  El recuadro rojo discontinuo marca las clases anidadas.

> La imagen es muy grande: ábrela aparte y amplíala para leer los métodos.
> No se dibujan las referencias a constantes como `SudokuBoard.SIZE`, porque las usan muchas clases.

## Pruebas

20 pruebas unitarias con JUnit 5 (`mvn test` o, en IntelliJ, clic derecho en `test` → *Run 'All Tests'*):

| Clase | Qué comprueba |
|---|---|
| `MementoTest` (9) | Restaurar estados, inmutabilidad del memento, rechazo de mementos ajenos, deshacer/rehacer, límite del historial y conversión a texto |
| `SudokuGameTest` (7) | Celdas fijas, conflictos, bloqueo al resolver, notificación a observadores y guardar/cargar partidas |
| `PuzzleBankTest` (4) | Que haya 1.000 puzzles reales por nivel, con solución única y correcta |

## Estructura

```
sudoku-memento/
├── docs/
│   ├── diagrama_uml_completo.png   diagrama UML completo
│   └── diagrama_uml_memento.png    diagrama UML memento
├── src/main/java/com/sudoku/
│   ├── memento/      Memento, Originator, MementoCodec, History (Caretaker)
│   ├── model/        SudokuBoard (Originator), Puzzle, Position, ReadableBoard, Grids
│   ├── game/         SudokuGame (Fachada), DefaultSudokuGame (+ Builder), GameObserver
│   ├── rules/        SudokuRules, ClassicSudokuRules
│   ├── generation/   Difficulty, PuzzleSource, adaptadores (banco real y Kaggle), factory, generador, solver
│   ├── persistence/  SaveGameRepository, FileSaveGameRepository
│   └── ui/           Launcher, SudokuApp, Navigator, StartView, GameView, GameTimer,
│                     BoardGrid, ControlBar, NumberPad, FileDialogs
├── src/main/resources/com/sudoku/
│   ├── puzzles/      easy.txt, medium.txt, hard.txt, diabolical.txt (puzzles reales) + LICENSE + README
│   └── ui/           sudoku.css
├── src/test/java/com/sudoku/
│   └── MementoTest, SudokuGameTest, PuzzleBankTest
└── pom.xml
```

## Ideas para ampliarlo (y qué patrón encajaría)

- **Modo notas / lápiz** (candidatos pequeños por celda): ampliar el `Snapshot` del memento.
- **Pistas** limitadas: un `HintStrategy` (Estrategia).
- **Puntuación** que reaccione a los eventos del juego: otro observador.
- **Temas visuales** claro/oscuro con familias de componentes: aquí sí encajaría **Abstract Factory**.
- **Registro de jugadas o autoguardado**: un **Decorador** sobre `SaveGameRepository`.