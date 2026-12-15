# Irrgarten — Juego de Laberinto y Combate 2D (Java / Swing)

Implementación en **Java** del juego por turnos **Irrgarten**, desarrollado como práctica final de la asignatura de **Programación y Diseño Orientado a Objetos (PDOO)** (2º curso del Grado en Ingeniería Informática, Universidad de Granada).

El proyecto aborda el diseño orientado a objetos avanzado, aplicando el patrón arquitectónico **Modelo-Vista-Controlador (MVC)**, herencia, clases abstractas, polimorfismo dinámico, tipos genéricos, gestión de estados y desacoplamiento mediante interfaces, contando con soporte tanto para **interfaz gráfica (Java Swing)** como para **modo consola (texto)**.

---

## 📋 Tabla de Contenidos

* [Características Principales](#-características-principales)
* [Arquitectura y Patrones de Diseño](#-arquitectura-y-patrones-de-diseño)
* [Estructura del Proyecto](#-estructura-del-proyecto)
* [Clases y Responsabilidades](#-clases-y-responsabilidades)
* [Requisitos Previos](#-requisitos-previos)
* [Compilación y Ejecución](#-compilación-y-ejecución)
  * [1. Desde la Terminal (Multiplataforma)](#1-desde-la-terminal-multiplataforma)
  * [2. Desde Visual Studio Code](#2-desde-visual-studio-code)
  * [3. Desde Apache NetBeans](#3-desde-apache-netbeans)
* [Reglas y Dinámica del Juego](#-reglas-y-dinámica-del-juego)
* [Contexto Académico](#-contexto-académico)
* [Autor](#-autor)
* [Licencia](#-licencia)

---

## 🚀 Características Principales

* **Doble Interfaz de Usuario (GUI y Modo Texto):**
  * **Modo Gráfico (`GuiUI`):** Ventana interactiva Swing con representación del laberinto, panel informativo de estadísticas (salud, inteligencia, fuerza, inventario de armas y escudos) y diálogo modal con botones direccionales para el control de los turnos.
  * **Modo Consola (`TextUI`):** Salida formateada por terminal para partidas ligeras o pruebas rápidas.
* **Laberinto 2D Dinámico:**
  * Tablero configurable con casillas transitables, muros/bloques, casillas de combate y casilla de salida.
  * Distribución aleatoria de monstruos y jugadores al iniciar la partida.
* **Sistema de Combate y Cartas:**
  * Combates por turnos entre jugadores y monstruos basados en potencia de ataque y capacidad defensiva modulada por tiradas aleatorias (`Dice`).
  * Desgaste de armas (`Weapon`) y escudos (`Shield`) tras cada uso.
  * Barajas de cartas genéricas (`CardDeck<T>`) para reposición automática y balanceada de equipamiento (`WeaponCardDeck`, `ShieldCardDeck`).
* **Evolución Polimórfica (Jugador Difuso / `FuzzyPlayer`):**
  * Mecánica especial donde un jugador puede transformarse en un jugador difuso, alterando su comportamiento de desplazamiento y cálculo de combate de forma estocástica mediante polimorfismo dinámico.
* **Sistema de Resurrección y Recompensas:**
  * Gestión de muertes de personajes, obtención de recompensas tras vencer monstruos y probabilidades de resurrección en turnos posteriores.

---

## 🧠 Arquitectura y Patrones de Diseño

El diseño sigue estrictamente los principios de la programación orientada a objetos y patrones clásicos de la ingeniería de software:

```text
       ┌──────────────┐         Eventos / Acciones
       │  Controller  │ ◄──────────────────────────────┐
       └──────┬───────┘                                │
              │                                        │
    Actualiza │ Notifica                               │ Lee entrada
              ▼                                        │
       ┌──────────────┐      Provee GameState    ┌─────┴──────┐
       │    Model     │ ───────────────────────► │    View    │
       │ (irrgarten)  │                          │  (UI/GUI)  │
       └──────────────┘                          └────────────┘
```

1. **Modelo-Vista-Controlador (MVC):**
   * **Modelo (`irrgarten`):** Encapsula el estado del mundo (`Game`, `Labyrinth`, `GameState`), la lógica de combate, las tiradas de dados y las entidades. Es completamente agnóstico de cómo se muestra la información.
   * **Vista (`UI`):** Desacoplada mediante la interfaz `UI`. Las implementaciones (`GuiUI`, `TextUI`) únicamente reciben un objeto inmutable de estado (`GameState`) y notifican la siguiente dirección seleccionada (`nextMove()`).
   * **Controlador (`controller`):** Bucle principal de juego en `Controller.java` que coordina los turnos consultando la vista y delegando la transición al modelo.
2. **Jerarquías de Clases y Polimorfismo:**
   * `LabyrinthCharacter` (abstracta) $\rightarrow$ Especializada por `Player` y `Monster`.
   * `Player` $\rightarrow$ Especializada por `FuzzyPlayer` (sobrescribe cálculo de ataque, defensa y desplazamiento).
   * `CombatElement` (abstracta) $\rightarrow$ Especializada por `Weapon` y `Shield`.
   * `CardDeck<T extends CombatElement>` $\rightarrow$ Implementación genérica reutilizada por `WeaponCardDeck` y `ShieldCardDeck`.
3. **Desacoplamiento del Estado:**
   * La clase `GameState` empaqueta la información que la vista necesita representar (tablero, jugadores, monstruo actual, log de eventos, estado del turno) sin exponer las referencias internas directas del modelo.

---

## 📁 Estructura del Proyecto

```text
├── .gitignore             # Filtros de exclusión para Git (build, bin, temporales)
├── LICENSE                # Licencia MIT
├── README.md              # Documentación técnica del proyecto
├── build.xml              # Script de construcción Apache Ant (NetBeans)
├── manifest.mf            # Manifiesto JAR
├── nbproject/             # Metadatos del proyecto Apache NetBeans
│   ├── project.properties
│   └── project.xml
└── src/                   # Código fuente en Java
    ├── controller/        # Capa Controlador (MVC)
    │   └── Controller.java
    ├── irrgarten/         # Capa Modelo (Lógica del juego y entidades)
    │   ├── CardDeck.java
    │   ├── CombatElement.java
    │   ├── Dice.java
    │   ├── Directions.java
    │   ├── FuzzyPlayer.java
    │   ├── Game.java
    │   ├── GameCharacter.java
    │   ├── GameState.java
    │   ├── Labyrinth.java
    │   ├── LabyrinthCharacter.java
    │   ├── Monster.java
    │   ├── Orientation.java
    │   ├── Player.java
    │   ├── Shield.java
    │   ├── ShieldCardDeck.java
    │   ├── Weapon.java
    │   └── WeaponCardDeck.java
    ├── Main/              # Puntos de entrada de la aplicación
    │   ├── Main.java          # Punto de entrada principal (GUI Swing)
    │   ├── MainText.java      # Punto de entrada en modo consola
    │   └── MainGUIDebug.java  # Utilidad de depuración gráfica
    └── UI/                # Capa Vista (Swing y Modo Texto)
        ├── Cursors.form       # Formulario gráfico NetBeans para el diálogo de cursores
        ├── Cursors.java       # Diálogo modal Swing con botones de dirección
        ├── GuiUI.form         # Formulario gráfico NetBeans de la ventana principal
        ├── GuiUI.java         # Interfaz gráfica Swing completa
        ├── TextUI.java        # Vista en modo texto
        └── UI.java            # Interfaz común de la Vista
```

---

## 🧩 Clases y Responsabilidades

| Clase / Módulo | Paquete | Responsabilidad principal |
| :--- | :--- | :--- |
| `Game` | `irrgarten` | Orquesta la partida: gestión de turnos, combates, jugadores, monstruos y resurrecciones. |
| `Labyrinth` | `irrgarten` | Representa la cuadrícula 2D, gestiona muros, posiciones y movimientos válidos. |
| `LabyrinthCharacter` | `irrgarten` | Clase abstracta base para personajes con posición, salud, fuerza e inteligencia. |
| `Player` / `FuzzyPlayer` | `irrgarten` | Jugador estándar y variante difusa con comportamiento estocástico polimórfico. |
| `Monster` | `irrgarten` | Entidad enemiga que defiende posiciones del laberinto. |
| `CardDeck<T>` | `irrgarten` | Baraja genérica con barajado automático (`shuffle`) y reparto de elementos. |
| `Weapon` / `Shield` | `irrgarten` | Equipamiento de ataque y defensa con límite de usos y descarte. |
| `Dice` | `irrgarten` | Generador de números pseudoaleatorios para resolver tiradas e iniciativas. |
| `GameState` | `irrgarten` | DTO (*Data Transfer Object*) inmutable con la foto fija del juego para la vista. |
| `Controller` | `controller` | Controlador del patrón MVC que enlaza las decisiones del usuario con el modelo. |
| `GuiUI` | `UI` | Vista Swing con soporte visual de inventario, tablero y eventos. |
| `TextUI` | `UI` | Vista alternativa por consola basada en texto plano. |

---

## 💻 Requisitos Previos

| Herramienta | Versión mínima | Comentario |
| :--- | :--- | :--- |
| **Java JDK** | 11 o superior (recomendado 17 o 21 LTS) | Necesario para compilar y ejecutar (`javac` / `java`). |
| **Git** | 2.x | Para el control de versiones. |
| **VS Code / NetBeans** | Opcional | Cualquier IDE con soporte de Java puede abrir y ejecutar el proyecto. |

---

## ⚙️ Compilación y Ejecución

### 1. Desde la Terminal (Multiplataforma)

No necesitas ningún IDE para compilar y probar el proyecto. Desde la raíz del repositorio:

#### Compilar el proyecto
```bash
# Compilar la versión gráfica
javac -d bin -sourcepath src src/Main/Main.java

# (Opcional) Compilar también la versión en modo texto
javac -d bin -sourcepath src src/Main/MainText.java
```

#### Ejecutar el juego
* **Modo Gráfico (GUI - Recomendado):**
  ```bash
  java -cp bin Main.Main
  ```
* **Modo Texto (Consola):**
  ```bash
  java -cp bin Main.MainText
  ```

---

### 2. Desde Visual Studio Code

1. Abre Visual Studio Code.
2. Abre la carpeta del repositorio (`File > Open Folder...`).
3. Asegúrate de tener instalada la extensión oficial **Extension Pack for Java** (de Microsoft / Red Hat).
4. Abre el archivo `src/Main/Main.java`.
5. Haz clic en el botón **Run** en la esquina superior derecha o pulsa `F5`.

---

### 3. Desde Apache NetBeans

1. Abre Apache NetBeans.
2. Selecciona **File > Open Project...** (`Ctrl + Shift + O`).
3. Elige la carpeta raíz del repositorio (NetBeans la reconocerá automáticamente gracias a `build.xml` y `nbproject/`).
4. Haz clic derecho sobre el proyecto y selecciona **Run** (o presiona `F6`).

---

## 🎮 Reglas y Dinámica del Juego

1. **Objetivo:** Uno o varios jugadores compiten por encontrar la salida del laberinto mientras sortean obstáculos y sobreviven a los encuentros.
2. **Turnos y Movimiento:**
   * En cada turno, el jugador activo elige una dirección de desplazamiento (`UP`, `DOWN`, `LEFT`, `RIGHT`).
   * Si la casilla destino contiene un obstáculo o muro, el movimiento no se produce.
3. **Combate:**
   * Si se entra en una casilla con un monstruo, se desata un combate a muerte.
   * El jugador calcula su potencia ofensiva sumando su fuerza y las armas disponibles.
   * El monstruo responde con su defensa; si sobrevive, contraataca.
   * El equipamiento pierde usos tras cada lance y acaba descartándose.
4. **Muerte y Resurrección:**
   * Si la salud del jugador llega a cero, queda incapacitado temporalmente hasta que consiga resucitar en un turno posterior o se convierta en `FuzzyPlayer`.
5. **Victoria:**
   * El primer jugador en alcanzar la casilla de salida con vida gana la partida.

---

## 👥 Contexto Académico

* **Asignatura:** Programación y Diseño Orientado a Objetos (PDOO)
* **Curso Académico:** 2º Curso — Grado en Ingeniería Informática
* **Institución:** Escuela Técnica Superior de Ingenierías Informática y de Telecomunicación (ETSIIT), Universidad de Granada (UGR).

---

## 👤 Autor

* **Adrián Moreno Frías**

---

## 📄 Licencia

Este proyecto está bajo la Licencia MIT. Consulta el archivo [LICENSE](LICENSE) para más información.

