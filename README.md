# HANDSHAKE · proyecto base

> **Tres jugadores. Un protocolo. Ninguno puede hacerlo solo.**

En TCP, una conexión no existe hasta que se completa el *three-way handshake* (SYN → SYN-ACK → ACK). En HANDSHAKE pasa lo mismo: tres jugadores con información incompleta solo ganan si se coordinan.

| Rol | En la mesa | En el juego |
| --- | --- | --- |
| **CIEGO** | No mira ninguna pantalla. Habla y oye. | Es el único que **actúa** (teclado). Su pantalla está en negro. |
| **SORDO** | Lleva cascos con música. Ve y habla. | **Ve el tablero**, pero no conoce el objetivo. Guía al Ciego con la voz. |
| **MUDO** | No puede hablar. Ve y oye. | **Conoce el objetivo**, pero no ve el tablero. Se lo explica al Sordo con gestos. |

Además hay un cuarto programa, el **MARCADOR**, que maneja vuestro grupo: registra a cada equipo visitante, lanza las partidas y muestra el **podio con los 5 mejores tiempos**, que se guarda en una base de datos.

---


## 1. Qué hay que tener instalado

- **JDK 17** o superior.
- **IntelliJ IDEA** (Community vale). Maven ya viene integrado.
- Nada más: la base de datos es **SQLite**, un fichero (`podio.db`) que se crea solo.



### El juego de ejemplo: «Secuencia secreta»

Cuadrícula de 5×5 con 4 casillas secretas numeradas.

- El **Mudo** ve dónde están y en qué orden.
- El **Sordo** ve la cuadrícula, el cursor del Ciego (azul) y las casillas ya activadas (verde).
- El **Ciego** mueve el cursor y activa con ESPACIO. Si activa la casilla que no toca, **pierde 10 segundos**.

Está para que veáis el sistema funcionando. Vuestro trabajo es sustituirlo por vuestra temática.

## 2. Jugar en red 

Necesitáis los ordenadores **en la misma red** (un router o el hotspot de un móvil; las Wi-Fi de invitados suelen bloquear la conexión entre equipos).

1. En el ordenador servidor, lanza **1 Servidor**. En la consola aparecen sus IPs, por ejemplo `192.168.1.34`.
2. En cada ordenador cliente, edita la configuración  del rol que le toca y cambia `localhost` por esa IP en *Program arguments*: `192.168.1.34 5000`.
3. Lanza cada cliente en su ordenador.

Sin IntelliJ (con el jar):

```bash
mvn package                       # genera target/handshake.jar
java -cp target/handshake.jar es.medac.handshake.servidor.Servidor 5000 Cocina 240 podio.db
java -cp target/handshake.jar es.medac.handshake.cliente.ClienteCiego 192.168.1.34 5000
java -cp target/handshake.jar es.medac.handshake.cliente.ClienteSordo 192.168.1.34 5000
java -cp target/handshake.jar es.medac.handshake.cliente.ClienteMudo 192.168.1.34 5000
java -cp target/handshake.jar es.medac.handshake.cliente.ClienteMarcador 192.168.1.34 5000
```

Argumentos del servidor: `puerto temática segundos ficheroBD` (todos opcionales).

## 4. Estructura del proyecto

```
src/main/java/es/medac/handshake/
├── comun/
│   ├── Protocolo.java          Mensajes y utilidades compartidas
│   └── Conexion.java           Conexión TCP de los clientes (envía y escucha líneas)
├── servidor/
│   ├── Servidor.java           main: abre el ServerSocket y lanza el temporizador
│   ├── ManejadorCliente.java   Un hilo por cliente conectado
│   ├── Partida.java            Estado de la partida y reglas comunes (¡aquí vive la asimetría!)
│   ├── Podio.java              Base de datos SQLite y top 5
│   ├── Juego.java              ← INTERFAZ que implementa cada temática
│   └── JuegoDemo.java          Juego de ejemplo
└── cliente/
    ├── ClienteBase.java        Ventana común: conectar, presentarse, recibir mensajes
    ├── ClienteVisual.java      Parte común del Sordo y del Mudo (reloj + cuadrícula)
    ├── PanelCuadricula.java    Dibuja una cuadrícula a partir de texto
    ├── ClienteCiego.java       Pantalla negra + teclado
    ├── ClienteSordo.java       Pinta BOARD
    ├── ClienteMudo.java        Pinta GOAL
    └── ClienteMarcador.java    Registro de equipos, partidas y podio
```

## 5. Cómo crear vuestra temática

1. **Diseñad antes de programar**: qué ve el Sordo, qué sabe el Mudo, qué teclas usa el Ciego y qué cuenta como error.
2. Cread `servidor/JuegoCocina.java` (o la vuestra) que implemente `Juego`:
   - `reiniciar()` prepara una partida nueva (objetivo aleatorio).
   - `tablero()` devuelve **en una línea** lo que verá el Sordo.
   - `objetivo()` devuelve **en una línea** lo que sabrá el Mudo.
   - `aplicarAccion(orden)` aplica una orden del Ciego y devuelve `NADA`, `ACIERTO`, `FALLO` o `VICTORIA`.
3. En `Servidor.crearJuego()` cambiad `new JuegoDemo()` por vuestro juego.
4. En `ClienteCiego.ordenDe()` añadid las teclas que necesitéis (R para rotar, 1–6 para elegir pieza…).
5. Si la cuadrícula se os queda corta, sustituid `PanelCuadricula` en el Sordo y el Mudo por vuestro propio panel (imágenes, colores, un dial…). El formato de `tablero()` y `objetivo()` lo decidís vosotros.
6. Lanzad el servidor con vuestra temática como segundo argumento, para que el podio sea el vuestro.

`Partida`, `ManejadorCliente`, `Podio` y el temporizador **no hace falta tocarlos**.

## 6. Protocolo

Mensajes de texto, **una línea por mensaje**: `TIPO datos`.

| Dirección | Mensaje | Quién | Significado |
| --- | --- | --- | --- |
| C → S | `HELLO <ROL>` | Todos | Me presento: `CIEGO`, `SORDO`, `MUDO` o `MARCADOR` |
| S → C | `WELCOME <ROL>` / `ERROR <motivo>` | Todos | Aceptado o rechazado (p. ej. rol ocupado) |
| S → C | `WAIT <n>/3` | Todos | Jugadores conectados |
| S → C | `STATE <estado>` | Todos | Cambio de estado de la partida |
| S → C | `THEME <temática>` | Marcador | Temática de esta mesa |
| C → S | `START <equipo>;<ciclo>` | Marcador | Registra al equipo visitante y empieza |
| S → C | `STARTED <segundos>` | Todos | La partida ha empezado |
| S → C | `TIME <segundos>` | Todos | Tiempo restante (cada segundo) |
| C → S | `ACTION <orden>` | Ciego | Acción del Ciego (`UP`, `DOWN`, `LEFT`, `RIGHT`, `PRESS`…) |
| S → C | `BOARD <tablero>` | **Solo Sordo** | Estado del tablero |
| S → C | `GOAL <objetivo>` | **Solo Mudo** | Objetivo |
| S → C | `FEEDBACK OK` / `FEEDBACK FAIL` | Solo Ciego | Para el pitido de acierto o fallo |
| S → C | `END WIN\|LOSE <segundos>` | Todos | Fin y tiempo empleado |
| S → C | `PODIUM pos;equipo;ciclo;seg;err\|…` | Marcador | Los 5 mejores tiempos |
| C → S | `RESTART` | Marcador | Nueva partida |

Podéis probar el servidor a mano, sin clientes, con `telnet localhost 5000` o `nc localhost 5000` y escribiendo `HELLO SORDO`.

## 7. Diagrama de estados del servidor

```mermaid
stateDiagram-v2
    [*] --> ESPERANDO_JUGADORES
    ESPERANDO_JUGADORES --> LISTOS: 3 jugadores conectados
    LISTOS --> ESPERANDO_JUGADORES: se va un jugador
    LISTOS --> EN_JUEGO: START (marcador)
    EN_JUEGO --> EN_JUEGO: ACTION / TIME
    EN_JUEGO --> PAUSA: se cae un jugador
    PAUSA --> EN_JUEGO: vuelve el jugador
    EN_JUEGO --> VICTORIA: objetivo completado
    EN_JUEGO --> DERROTA: el tiempo llega a 0
    VICTORIA --> LISTOS: RESTART
    DERROTA --> LISTOS: RESTART
```

Adaptadlo a vuestro juego (si tenéis fases, niveles, etc.) y dejadlo en **vuestro** README.

## 8. Base de datos y podio

- Fichero: `podio.db` (SQLite) en la carpeta desde la que se lanza el servidor. No se sube a GitHub (`.gitignore`).
- Cada partida terminada se guarda, gane o pierda. **Solo las victorias entran en el podio.**
- **Orden del podio:** menos tiempo primero; a igual tiempo, menos errores.
- El tiempo empleado incluye las penalizaciones: cada error resta 10 s del reloj.

```sql
CREATE TABLE resultados (
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    tematica  TEXT    NOT NULL,
    equipo    TEXT    NOT NULL,
    ciclo     TEXT    NOT NULL,
    segundos  INTEGER NOT NULL,
    errores   INTEGER NOT NULL,
    victoria  INTEGER NOT NULL,   -- 1 ganó, 0 perdió
    fecha     TEXT    NOT NULL
);
```

Para ver los datos: en IntelliJ Ultimate, panel *Database → + → Data Source → SQLite* y elige `podio.db`. En Community, [DB Browser for SQLite](https://sqlitebrowser.org/).


## 9. Problemas frecuentes

| Problema | Solución |
| --- | --- |
| El cliente se queda en «Conectando…» | IP o puerto mal puestos, o no estáis en la misma red. Probad `ping` a la IP del servidor. |
| Funciona en local pero no en red | Cortafuegos de Windows: la primera vez que arranca el servidor, permite el acceso a Java en redes privadas **y públicas**. |
| `Address already in use` | Ya hay un servidor abierto. Ciérralo o usa otro puerto. |
| «El rol X ya está ocupado» | Ese rol ya está conectado. Cada rol solo puede abrirse una vez. |
| El Ciego no responde a las teclas | Haz clic en la ventana negra para darle el foco. |
| IntelliJ marca en rojo el `import` de SQLite | Recarga Maven: botón *Reload All Maven Projects*. |



