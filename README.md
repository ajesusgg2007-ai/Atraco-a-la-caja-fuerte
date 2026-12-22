# HANDSHAKE · Atraco a la caja fuerte

> **Tres ladrones. Un dial. Cuatro cifras. Ninguno puede abrirla solo.**

En TCP, una conexión no existe hasta que se completa el *three-way handshake* (SYN → SYN-ACK → ACK). Aquí pasa lo mismo: la caja solo se abre si los tres jugadores se coordinan.

## 1. Integrantes y roles

| Integrante | Papel en el grupo |
| --- | --- |
| Nombre 1 | _p. ej. servidor y lógica del juego_ |
| Nombre 2 | _p. ej. clientes y paneles_ |
| Nombre 3 | _p. ej. README, pruebas y montaje de la mesa_ |

## 2. Temática: atraco a la caja fuerte

Cada partida genera un **código secreto de 4 cifras (0–9)** (por defecto; se puede cambiar en *Ajustes*) y coloca el dial en una posición al azar. La dificultad es **asequible**: un solo dial de 10 números, el progreso nunca se pierde y girar no penaliza.

| Rol | En la mesa | En el juego |
| --- | --- | --- |
| **CIEGO** | Antifaz o biombo. Habla y oye. | Es el único que actúa: **← / →** giran el dial una posición (del 9 se pasa al 0) y **ESPACIO** pulsa el número que marca. Su pantalla está en negro. Oye **un pitido** al acertar una cifra y **dos** al fallar. |
| **SORDO** | Orejeras. Ve y habla. | Ve el **dial** (el número que marca la aguja), **las manos** del Ciego (lo último que hizo: ↺ gira a la izquierda, ↻ a la derecha, pulsa ✓ o pulsa ✗) y **4 luces** con las cifras ya metidas. **No conoce el código.** |
| **MUDO** | No puede hablar. Ve y oye. | Ve **solo el código** en grande. Se lo explica al Sordo **con los dedos**. **No ve el dial ni el progreso**, pero oye al Sordo y al Ciego. |

**Reglas**
- Hay que meter las 4 cifras **en orden**.
- Pulsar un número equivocado es un **error**: **−10 s** del reloj (por defecto). Las cifras ya metidas se conservan.
- Con la 4.ª cifra correcta, **la caja se abre: victoria**. Si el reloj llega a 0, **derrota**.
- Podio: los **5 mejores tiempos** (solo victorias). A igual tiempo, gana quien tenga **menos errores**.

### El atraco completo: caja fuerte → bóveda (temática `Atraco`, por defecto)

Por defecto el servidor encadena los dos minijuegos en **una sola partida**: al abrir la caja fuerte empieza en el acto la bóveda, con el mismo reloj. Solo se gana al abrir la bóveda, y el podio guarda un único tiempo (con los errores de las dos). Con las temáticas `CajaFuerte` o `Boveda` se juega solo uno de los dos.

### La bóveda

La bóveda tiene **3 fases seguidas**, con los mismos roles:

| Fase | Sordo ve | Mudo ve | Ciego hace |
| --- | --- | --- | --- |
| **1 · Alarma** | 5 cables de colores (orden al azar), cuáles están cortados y cuál tiene el Ciego en la mano | Los **3 colores** que hay que cortar, **en orden** | **← / →** elegir cable · **ESPACIO** cortar. Un cable equivocado = error (no se corta) |
| **2 · Dial** | El dial de siempre | El código de siempre | Igual que la caja fuerte normal |
| **3 · Cerrojos** | 4 pestillos (arriba/abajo) y cuál tiene seleccionado | El **patrón** que deben formar (p. ej. ▲▼▼▲) | **← / →** elegir · **↑ / ↓** mover · **ESPACIO** girar el volante. Patrón correcto = **victoria**; incorrecto = error |

El Ciego oye un pitido por cada cable bien cortado o cifra acertada, y el Mudo ve al momento el objetivo de la fase nueva. Los *Ajustes* (duración, cifras del dial y penalización) se aplican igual. Cada temática (`Atraco`, `CajaFuerte`, `Boveda`) tiene su propio podio.

Lanzarlo: `java -cp target/handshake.jar es.medac.handshake.servidor.Servidor 5000 Atraco 360 podio.db` (o `CajaFuerte` / `Boveda` para jugar solo uno). Para el atraco completo se recomiendan unos 360 s.

### Ajustes de partida (desde el Marcador)

El botón **Ajustes…** del Marcador cambia, **entre partidas** y sin reiniciar el servidor:

| Ajuste | Por defecto | Rango |
| --- | --- | --- |
| Duración | 180 s | 30–600 s |
| Cifras del código | 4 | 3–6 |
| Penalización por error | 10 s | 0–60 s |

El servidor valida los valores y los aplica desde la siguiente partida. Durante una partida (o en pausa), *Ajustes* y *Vaciar podio* están bloqueados. **Fijad los ajustes antes de las partidas oficiales y pulsad *Vaciar podio*** para borrar las pruebas: si se cambian a mitad del día, los tiempos del podio dejan de ser comparables.

## 3. Reglas de mesa

- **Montaje:** PC 1 = servidor + Ciego + Marcador (con el podio a la vista del público) · PC 2 = Sordo · PC 3 = Mudo.
- **Ciego:** antifaz o biombo de cartón delante de su pantalla. Solo toca ← → y ESPACIO.
- **Sordo:** orejeras de protección acústica, o cascos con cancelación y ruido blanco a **volumen moderado** (nunca música muy alta). No puede mirar la pantalla del Mudo.
- **Mudo:** prohibido hablar, susurrar, señalar teclas o escribir. Solo gestos con las manos. No puede mirar la pantalla del Sordo.
- Las pantallas del Sordo y del Mudo se colocan de forma que **ninguno vea la del otro**.
- **Higiene:** limpiar las orejeras con toallitas, o cambiar las fundas desechables, entre equipo y equipo.
- Un miembro del grupo maneja el **Marcador**: registra al equipo (nombre y ciclo), pulsa *Empezar* y, al acabar, *Nueva partida*.

## 4. Cómo lanzarlo

Hace falta **JDK 17 o superior** e **IntelliJ IDEA** (Community vale, ya trae Maven).

### En un solo ordenador (para probar)
1. Abre el proyecto en IntelliJ y espera a que importe Maven.
2. En el desplegable de configuraciones elige **Partida local completa** y pulsa ▶. Se abren el servidor y las 4 ventanas.
3. En el **Marcador** escribe el equipo, elige ciclo y pulsa **Empezar partida**.
4. Haz clic en la **ventana negra (Ciego)** para darle el foco y juega con ← → y ESPACIO.

### En red (el día 23): IP y puerto configurables
Todos los ordenadores tienen que estar **en la misma red**. Lo mejor es un router o el hotspot de un móvil, porque las Wi-Fi de invitados suelen bloquear la conexión entre equipos.

1. En el PC 1 lanza **1 Servidor**. La consola muestra sus IPs, p. ej. `192.168.1.34`.
2. En el PC 2 (Sordo) y el PC 3 (Mudo), en *Edit Configurations… → Program arguments*, cambia `localhost 5000` por `IP_DEL_SERVIDOR PUERTO`, p. ej. `192.168.1.34 5000`.
3. Lanza cada cliente en su ordenador. En el PC 1 lanza también el Ciego y el Marcador (con `localhost`).

Con el jar, sin IntelliJ:

```bash
mvn package    # compila, pasa los tests y genera target/handshake.jar
java -cp target/handshake.jar es.medac.handshake.servidor.Servidor 5000 Atraco 360 podio.db
java -cp target/handshake.jar es.medac.handshake.cliente.ClienteCiego     localhost    5000
java -cp target/handshake.jar es.medac.handshake.cliente.ClienteMarcador  localhost    5000
java -cp target/handshake.jar es.medac.handshake.cliente.ClienteSordo     192.168.1.34 5000
java -cp target/handshake.jar es.medac.handshake.cliente.ClienteMudo      192.168.1.34 5000
```

- Servidor: `puerto temática segundos ficheroBD`. Todos son opcionales; por defecto `5000 Atraco 180 podio.db`; temáticas: `Atraco` (las dos seguidas), `CajaFuerte` o `Boveda`. Los segundos son la duración inicial; luego se cambia desde *Ajustes* en el Marcador.
- Clientes: `ipServidor puerto`. Por defecto `localhost 5000`.

## 5. Protocolo

TCP, mensajes de texto, **una línea por mensaje**: `TIPO datos`.

| Dirección | Mensaje | Quién | Significado |
| --- | --- | --- | --- |
| C → S | `HELLO <ROL>` | Todos | Me presento: `CIEGO`, `SORDO`, `MUDO` o `MARCADOR` |
| S → C | `WELCOME <ROL>` / `ERROR <motivo>` | Todos | Aceptado o rechazado (p. ej. rol ocupado) |
| S → C | `WAIT <n>/3` | Todos | Jugadores conectados |
| S → C | `STATE <estado>` | Todos | Cambio de estado de la partida |
| S → C | `THEME <temática>` | Todos | Temática de esta mesa (`Atraco`, `CajaFuerte` o `Boveda`): cada cliente elige textos y paneles |
| C → S | `START <equipo>;<ciclo>` | Marcador | Registra al equipo visitante y empieza |
| S → C | `STARTED <segundos>` | Todos | La partida ha empezado |
| S → C | `TIME <segundos>` | Todos | Tiempo restante (cada segundo y tras cada error) |
| C → S | `ACTION LEFT` / `ACTION RIGHT` | Solo Ciego | Gira el dial una posición |
| C → S | `ACTION PRESS` | Solo Ciego | Pulsa el número que marca el dial (Bóveda: también corta el cable / gira el volante) |
| C → S | `ACTION UP` / `ACTION DOWN` | Solo Ciego | Bóveda, fase 3: sube o baja el pestillo seleccionado |
| S → C | `BOARD <dial>;<hechos>;<total>;<manos>` | **Solo Sordo** | Ej. `BOARD 7;2;4;IZQ`: el dial marca 7, hay 2 de 4 cifras metidas y lo último fue girar a la izquierda. `manos` ∈ `-`, `IZQ`, `DER`, `OK`, `FALLO` |
| S → C | `GOAL <código>` | **Solo Mudo** | Ej. `GOAL 4821` |
| S → C | `BOARD <FASE>\|…` | **Solo Sordo** | Bóveda. Ej. `BOARD CABLES\|2\|ROJO,AZUL*,…\|OK` (cursor, cables con `*` = cortado, manos) · `BOARD DIAL\|7;2;4;IZQ` · `BOARD CERROJOS\|1\|UDDU\|-` |
| S → C | `GOAL <FASE>\|…` | **Solo Mudo** | Bóveda. Ej. `GOAL CABLES\|ROJO,BLANCO,VERDE` · `GOAL DIAL\|4821` · `GOAL CERROJOS\|UUDU`. Se reenvía en cada cambio de fase (y al pasar de la caja a la bóveda en `Atraco`) |
| S → C | `FEEDBACK OK` / `FEEDBACK FAIL` | Solo Ciego | Un pitido (acierto) o dos (fallo) |
| S → C | `END WIN\|LOSE <segundos>` | Todos | Fin y tiempo empleado |
| S → C | `PODIUM pos;equipo;ciclo;seg;err\|…` | Marcador | Los 5 mejores tiempos |
| C → S | `RESTART` | Marcador | Nueva partida (nuevo código) sin reiniciar el servidor |
| C → S | `CONFIG <seg>;<cifras>;<penalización>` | Marcador | Cambia los ajustes (solo fuera de partida). Ej. `CONFIG 240;5;15` |
| S → C | `CONFIG <seg>;<cifras>;<penalización>` | Marcador | Ajustes vigentes: al conectarse y tras cada cambio |
| C → S | `CLEAR` | Marcador | Vacía el podio de la temática (solo fuera de partida); el servidor responde con `PODIUM` |

**Asimetría impuesta por el servidor:** `Partida` solo envía `BOARD` al socket del Sordo y `GOAL` al del Mudo. El código no viaja nunca hacia el Sordo ni hacia el Ciego, y el dial nunca viaja hacia el Mudo. El servidor también rechaza `ACTION` si no viene del Ciego, y `START`/`RESTART`/`CONFIG`/`CLEAR` si no vienen del Marcador.

## 6. Diagrama de estados del servidor

```mermaid
stateDiagram-v2
    [*] --> ESPERANDO_JUGADORES
    ESPERANDO_JUGADORES --> LISTOS: 3 jugadores conectados
    LISTOS --> ESPERANDO_JUGADORES: se va un jugador
    LISTOS --> EN_JUEGO: START equipo;ciclo (marcador)
    EN_JUEGO --> EN_JUEGO: LEFT / RIGHT (gira el dial)
    EN_JUEGO --> EN_JUEGO: PRESS correcto (cifra +1)
    EN_JUEGO --> EN_JUEGO: PRESS incorrecto (−10 s)
    EN_JUEGO --> PAUSA: se cae un jugador
    PAUSA --> EN_JUEGO: vuelve el jugador
    EN_JUEGO --> VICTORIA: 4.ª cifra correcta (caja abierta)
    EN_JUEGO --> DERROTA: el tiempo llega a 0
    VICTORIA --> LISTOS: RESTART (nuevo código)
    DERROTA --> LISTOS: RESTART (nuevo código)
```

## 7. ¿Por qué cliente-servidor y no peer-to-peer?

El juego depende de que **cada jugador vea solo su parte**, y eso solo se puede garantizar si existe una única autoridad que tenga toda la información y decida qué recibe cada uno. En un modelo peer-to-peer, el código secreto y el estado del dial tendrían que estar en varios equipos o viajar entre ellos: cualquiera podría leerlo (con Wireshark o modificando su cliente) y la asimetría dependería de la buena fe de cada programa. Con cliente-servidor:
- el servidor guarda el código, valida cada acción (solo el Ciego puede actuar) y envía a cada rol únicamente lo suyo
- hay **un solo reloj** y **una sola base de datos**, así que no se pueden desincronizar ni duplicar resultados
- cada cliente solo necesita conocer **una IP y un puerto**, en lugar de conectarse con todos los demás

## 8. Base de datos y podio

- Fichero `podio.db` (SQLite) en la carpeta desde la que se lanza el servidor. Se crea solo y no se sube a GitHub.
- Cada partida terminada se guarda, gane o pierda. **Solo las victorias entran en el podio**: menos tiempo primero y, a igual tiempo, menos errores. El tiempo incluye las penalizaciones.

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

**Vaciar podio** (Marcador): borra, tras confirmar, todos los resultados de la temática. No se puede deshacer.


## 9. Estructura del proyecto

```
src/main/java/es/medac/handshake/
├── comun/       Protocolo.java (mensajes) · Ajustes.java (duración, cifras, penalización) · Conexion.java (TCP de los clientes)
├── servidor/
│   ├── Servidor.java           main: ServerSocket, temporizador, IPs
│   ├── ManejadorCliente.java   Un hilo por cliente
│   ├── Partida.java            Estados, reglas comunes y asimetría
│   ├── Podio.java              SQLite y top 5
│   ├── Juego.java              Interfaz de la temática
│   ├── JuegoCajaFuerte.java    ← nuestro juego: código, dial y aciertos/fallos
│   ├── JuegoBoveda.java        ← modo difícil: cables → dial → cerrojos
│   └── JuegoEncadenado.java    ← «Atraco»: varios minijuegos en una partida
└── cliente/
    ├── ClienteBase.java        Ventana común: conectar y recibir
    ├── ClienteVisual.java      Reloj + panel central (Sordo y Mudo)
    ├── PanelDatos.java         Panel central genérico
    ├── PanelDial.java          Sordo: dial, luces y manos
    ├── PanelCodigo.java        Mudo: el código en grande
    ├── PanelBoveda.java        Sordo: cables / dial / cerrojos según la fase
    ├── PanelManual.java        Mudo: objetivo de cada fase
    ├── ClienteCiego.java       Pantalla negra + ← → ↑ ↓ ESPACIO
    ├── ClienteSordo.java / ClienteMudo.java
    └── ClienteMarcador.java    Registro de equipos, partidas, podio y CSV
src/test/java/.../JuegoCajaFuerteTest.java   Reglas del juego y asimetría
src/test/java/.../JuegoBovedaTest.java       Fases de la Bóveda, fallos y asimetría
src/test/java/.../JuegoEncadenadoTest.java   Paso de un minijuego al siguiente
```

## 10. Problemas frecuentes

| Problema | Solución |
| --- | --- |
| El cliente se queda en «Conectando…» | IP o puerto mal puestos, o no estáis en la misma red. Probad `ping` a la IP del servidor. |
| Funciona en local pero no en red | Cortafuegos de Windows: la primera vez que arranca el servidor, permite el acceso a Java en redes privadas **y públicas**. |
| `Address already in use` | Ya hay un servidor abierto. Ciérralo o usa otro puerto. |
| «El rol X ya está ocupado» | Cada rol solo puede abrirse una vez. |
| El Ciego no responde a las teclas | Haz clic en la ventana negra para darle el foco. |
| IntelliJ marca en rojo el `import` de SQLite | *Reload All Maven Projects*. |
