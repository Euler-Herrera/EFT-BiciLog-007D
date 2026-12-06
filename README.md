# BiciLog

**Sistema de gestión de servicio de transporte en bicicleta**

Aplicación de escritorio desarrollada en Java 21 y JavaFX, con arquitectura Modelo-Vista-Controlador (MVC) y patrón DAO/Repository. Permite registrar, consultar, buscar en tiempo real, editar y eliminar solicitudes de envío de documentos y de paquetes, calcular su valor en pesos chilenos y guardar los datos en MySQL.

![Java](https://img.shields.io/badge/Java-21-1E3A5F)
![JavaFX](https://img.shields.io/badge/JavaFX-MVC-EA580C)
![Maven](https://img.shields.io/badge/Maven-build-0F172A)
![MySQL](https://img.shields.io/badge/MySQL-8.0%2B-0284C7)

> Proyecto académico de **DSY1102 – Programación Orientada a Objetos** (Evaluación Final Transversal 2026-2, sección 007D).
> Todos los datos son ficticios y la aplicación funciona de forma local, sin servicios externos.

---

## Contexto del problema

BiciLog es un servicio ficticio de transporte en bicicleta que gestiona solicitudes de **envío de documentos** y de **envío de paquetes**. Hasta ahora llevaba sus registros en planillas manuales, lo que provocaba códigos duplicados, errores de cobro y dificultades de seguimiento.

La aplicación reemplaza esas planillas y permite:

- registrar solicitudes asociadas a un remitente, que puede ser uno existente o uno creado en el mismo flujo, con códigos únicos (`ENV-0000` para las solicitudes y `ENT-0000` para los remitentes);
- calcular automáticamente el costo total en pesos chilenos (CLP) de forma polimórfica, según el tipo de envío;
- listar las solicitudes, filtrarlas en tiempo real, editarlas (con el código bloqueado) y eliminarlas con confirmación;
- aplicar las reglas del caso, incluidas la variante **R2** (máximo 5 solicitudes por remitente) y la variante **I2** (estilo distinto por estado en las filas de la tabla);
- guardar toda la información en **MySQL** mediante JDBC y sentencias parametrizadas.

---

## Equipo

| Integrante | Usuario de GitHub | Áreas principales |
|---|---|---|
| Valentina Sepúlveda | [@valentsepulvedaa-svg](https://github.com/valentsepulvedaa-svg) | Modelo OOP, arquitectura DAO/Repository, vistas JavaFX/CSS y documentación |
| Euler Herrera | [@Euler-Herrera](https://github.com/Euler-Herrera) | Configuración inicial del repositorio, estructura base y apoyo en persistencia |

- **Sección:** 007D
- **Docente:** Ricardo Mauricio Gonzalez
- **Variantes asignadas:** `R2` (máximo 5 solicitudes por remitente) e `I2` (estilo distinto por estado en las filas de la tabla)
- **Repositorio público:** https://github.com/Euler-Herrera/EXAMEN-TRANSVERSAL-BICILOG

---

## Reglas de negocio (C1 a C8 y variantes)

### Tipos de solicitud y cálculo del valor

`OrdenEnvio` es la clase abstracta base. Reúne los atributos comunes (`codigo`, `descripcion`, `cantidadEnvios`, `estado` y la referencia a `Remitente`). Cada subtipo agrega dos atributos propios, redefine `calcularValor()` e implementa la interfaz de negocio `Resumible` (`obtenerResumen()`).

| Tipo | Atributos propios y restricciones | Fórmula de cálculo (CLP) |
|---|---|---|
| `EnvioDocumentos` | `kilometros` (`1` a `500`), `prioridad` (`normal` / `urgente`) | `cantidadEnvios × kilometros × tarifa` (normal: `50 CLP` · urgente: `150 CLP`) |
| `EnvioPaquete` | `tamano` (`pequeño` / `mediano`), `proteccion` (`simple` / `reforzada`) | `cantidadEnvios × (tarifaTamano + recargoProteccion)` (pequeño: `2.000 CLP` · mediano: `3.500 CLP` · simple: `0 CLP` · reforzada: `500 CLP`) |

Casos de referencia del enunciado:

| Solicitud | Datos de entrada | Valor esperado |
|---|---|---|
| `ENV-0001` | `EnvioDocumentos`, 2 envíos, 10 kilómetros, `urgente` | `3.000 CLP` |
| `ENV-0002` | `EnvioPaquete`, 3 envíos, `mediano`, `reforzada` | `12.000 CLP` |

### Entidades, estados y validaciones

- **Remitente (C4):** código único con formato `ENT-0000` (por ejemplo, `ENT-0001`); nombre y correo ficticios obligatorios, con correo de formato válido. Un remitente puede tener cero o muchas solicitudes, y cada solicitud pertenece a exactamente un remitente (relación 1:N).
- **Código de solicitud (C5):** formato `ENV-0000` (por ejemplo, `ENV-0001` o `ENV-0025`); es único entre ambos tipos de envío e inmutable después del registro.
- **Estados (C6):** `Pendiente`, `En proceso` y `Finalizada`. Toda solicitud nueva comienza en `Pendiente` y puede cambiarse entre los tres estados, sin orden obligatorio ni bloqueo final.
- **Validaciones (C7):** descripción y datos del remitente no vacíos; `cantidadEnvios` entre 1 y 100; rangos y opciones válidas según el tipo; código válido y no duplicado. Los errores se informan al usuario con mensajes descriptivos y se manejan con excepciones específicas (`ValidacionException` y `PersistenciaException`).
- **Variante R2:** máximo de 5 solicitudes por remitente, contando todos los estados. La sexta solicitud de un remitente se rechaza con un mensaje. Al editar, si el remitente no cambia no se vuelve a contar la solicitud editada; si se reasigna a otro remitente, se verifica que este tenga menos de 5 solicitudes.
- **Variante I2:** cada fila de la `TableView` recibe una clase CSS distinta según el estado de la solicitud (`Pendiente`, `En proceso` o `Finalizada`).

---

## Arquitectura

La aplicación usa el patrón **MVC**, desacoplado de la persistencia mediante **DAO / Repository**:

- **Vistas** (`FXML` + `CSS`): capturan la interacción del usuario y delegan los eventos en los controladores.
- **Controladores** (`MainController`, `FormularioOrdenController`): validan la entrada, gestionan la navegación entre ventanas y actualizan la `ObservableList`. Se comunican **únicamente** con `OrdenEnvioRepository`.
- **Repository** (`OrdenEnvioRepository`): centraliza las operaciones de negocio, como el conteo de solicitudes por remitente para R2 y las búsquedas sobrecargadas. Depende solo de las interfaces `OrdenEnvioDAO` y `RemitenteDAO`, cuyas implementaciones recibe por inyección en el constructor.
- **DAO concretos y conexión** (`OrdenEnvioMySQLDAO`, `RemitenteMySQLDAO`, `ConexionMySQL`): encapsulan todo el acceso a MySQL con `PreparedStatement` y cierre seguro de recursos.

### Diagrama de arquitectura

```mermaid
flowchart LR
    subgraph Vista ["Capa Vista (JavaFX)"]
        V1["MainView.fxml"]
        V2["FormularioOrdenView.fxml"]
        CSS["estilos.css"]
    end

    subgraph Controlador ["Capa Controlador (MVC)"]
        C1["MainController"]
        C2["FormularioOrdenController"]
    end

    subgraph Negocio ["Repository y Modelo OOP"]
        REP["OrdenEnvioRepository"]
        MOD["OrdenEnvio / EnvioDocumentos / EnvioPaquete / Remitente / Resumible"]
    end

    subgraph Persistencia ["Capa DAO y JDBC"]
        IDAO["«interface» OrdenEnvioDAO / RemitenteDAO"]
        MDAO["OrdenEnvioMySQLDAO / RemitenteMySQLDAO"]
        CON["ConexionMySQL"]
        DB[("MySQL 8.0+")]
    end

    V1 <--> C1
    V2 <--> C2
    CSS -.-> V1
    CSS -.-> V2
    C1 --> REP
    C2 --> REP
    REP --> MOD
    REP --> IDAO
    MDAO -. implementa .-> IDAO
    MDAO --> CON
    CON <--> DB
```

### Diagrama de clases del dominio

```mermaid
classDiagram
    class Resumible {
        <<interface>>
        +obtenerResumen() String
    }

    class Remitente {
        -String codigo
        -String nombre
        -String correo
        +Remitente(String codigo, String nombre, String correo)
        +getCodigo() String
        +getNombre() String
        +setNombre(String nombre) void
        +getCorreo() String
        +setCorreo(String correo) void
    }

    class OrdenEnvio {
        <<abstract>>
        -String codigo
        -String descripcion
        -int cantidadEnvios
        -String estado
        -Remitente remitente
        +OrdenEnvio(String codigo, String descripcion, int cantidadEnvios, String estado, Remitente remitente)
        +calcularValor()* int
        +getTipo()* String
        +getCodigo() String
        +getDescripcion() String
        +setDescripcion(String descripcion) void
        +getCantidadEnvios() int
        +setCantidadEnvios(int cantidadEnvios) void
        +getEstado() String
        +setEstado(String estado) void
        +getRemitente() Remitente
        +setRemitente(Remitente remitente) void
    }

    class EnvioDocumentos {
        -int kilometros
        -String prioridad
        +EnvioDocumentos(String codigo, String descripcion, int cantidadEnvios, String estado, Remitente remitente, int kilometros, String prioridad)
        +calcularValor() int
        +obtenerResumen() String
        +getTipo() String
        +getKilometros() int
        +setKilometros(int kilometros) void
        +getPrioridad() String
        +setPrioridad(String prioridad) void
    }

    class EnvioPaquete {
        -String tamano
        -String proteccion
        +EnvioPaquete(String codigo, String descripcion, int cantidadEnvios, String estado, Remitente remitente, String tamano, String proteccion)
        +calcularValor() int
        +obtenerResumen() String
        +getTipo() String
        +getTamano() String
        +setTamano(String tamano) void
        +getProteccion() String
        +setProteccion(String proteccion) void
    }

    OrdenEnvio "0..*" --> "1" Remitente : pertenece a
    OrdenEnvio <|-- EnvioDocumentos
    OrdenEnvio <|-- EnvioPaquete
    Resumible <|.. EnvioDocumentos
    Resumible <|.. EnvioPaquete
```

### Responsabilidades por capa

| Capa | Responsabilidad | Clases en este proyecto |
|---|---|---|
| **Modelo** (`model`) | Entidades de dominio, validaciones de negocio, cálculo polimórfico y resumen | `OrdenEnvio`, `EnvioDocumentos`, `EnvioPaquete`, `Remitente`, `Resumible`, `ValidacionException` |
| **Vista** (`view` / `css`) | Interfaces declarativas FXML y hoja de estilos propia | `MainView.fxml`, `FormularioOrdenView.fxml`, `estilos.css` |
| **Controlador** (`controller`) | Inicialización, eventos, navegación entre ventanas, filtrado y estilos por fila | `MainController`, `FormularioOrdenController` |
| **Repository** (`repository`) | Punto único de acceso para controladores, regla `R2` y búsquedas sobrecargadas | `OrdenEnvioRepository` |
| **Interfaz DAO** (`dao`) | Contrato desacoplado de persistencia | `OrdenEnvioDAO`, `RemitenteDAO` |
| **DAO concreto** (`dao`) | Operaciones CRUD JDBC con `PreparedStatement` y mapeo de entidades | `OrdenEnvioMySQLDAO`, `RemitenteMySQLDAO`, `PersistenciaException` |
| **Conexión** (`database`) | Parámetros centralizados, apertura y cierre seguro de conexión | `ConexionMySQL` |
| **Aplicación** (`app`) | Punto de entrada JavaFX y ensamblaje de dependencias | `MainApp`, `Launcher` |

---

## Base de datos

- **Motor:** MySQL 8.0.16 o superior (desde esa versión MySQL aplica realmente las restricciones `CHECK`).
- **Modelo entidad-relación:** `database/MER_BiciLog.png`
- **Script de creación y datos ficticios:** `database/bicilog.sql`
- **Conexión:** está centralizada en `database.ConexionMySQL`, que se conecta a `jdbc:mysql://localhost:3306/bicilog_db` con el usuario `alumno_java`, que solo tiene privilegios de `SELECT`, `INSERT`, `UPDATE` y `DELETE`. El script SQL crea ese usuario.

### Representación de los subtipos

La herencia se modela con una tabla por subtipo: una tabla padre con los datos comunes y una tabla hija por cada subtipo con sus atributos propios. Así no hay columnas nulas y el esquema se mantiene en Tercera Forma Normal (3FN).

| Tabla | Contenido |
|---|---|
| `remitente` | `codigo` (PK, `ENT-0000`), `nombre`, `correo` |
| `orden_envio` | `codigo` (PK, `ENV-0000`), `tipo`, `descripcion`, `cantidad_envios`, `estado`, `remitente_codigo` (FK) |
| `envio_documentos` | `orden_codigo` (PK y FK), `kilometros`, `prioridad` |
| `envio_paquete` | `orden_codigo` (PK y FK), `tamano`, `proteccion` |

Las tablas hijas usan `ON DELETE CASCADE`: al eliminar una orden se elimina también su detalle.

---

## Cómo ejecutar

### Requisitos

- JDK 21
- Apache Maven 3.9 o superior
- MySQL Server 8.0.16 o superior

### Pasos

1. Clonar el repositorio:
   ```bash
   git clone [https://github.com/Euler-Herrera/EXAMEN-TRANSVERSAL-BICILOG.git](https://github.com/Euler-Herrera/EXAMEN-TRANSVERSAL-BICILOG.git)
   ```
2. Crear la base de datos, el usuario `alumno_java` y los datos de ejemplo (se necesita una cuenta con permiso para crear usuarios, como `root`):
   ```bash
   mysql -u root -p < database/bicilog.sql
   ```
3. Revisar los parámetros de conexión (`URL`, `USER` y `PASSWORD`) en `src/main/java/database/ConexionMySQL.java`. El nombre de la base debe escribirse igual, con las mismas mayúsculas y minúsculas, en el script y en la URL.
4. Ejecutar la aplicación:
   ```bash
   mvn clean javafx:run
   ```
   También puede ejecutarse la clase `app.MainApp` desde el IDE.

---

## Estructura del repositorio

```text
├── database/
│   ├── MER_BiciLog.png
│   └── bicilog.sql
├── src/
│   └── main/
│       ├── java/
│       │   ├── app/
│       │   │   ├── Launcher.java
│       │   │   └── MainApp.java
│       │   ├── controller/
│       │   │   ├── MainController.java
│       │   │   └── FormularioOrdenController.java
│       │   ├── dao/
│       │   │   ├── OrdenEnvioDAO.java
│       │   │   ├── OrdenEnvioMySQLDAO.java
│       │   │   ├── RemitenteDAO.java
│       │   │   ├── RemitenteMySQLDAO.java
│       │   │   └── PersistenciaException.java
│       │   ├── database/
│       │   │   └── ConexionMySQL.java
│       │   ├── model/
│       │   │   ├── EnvioDocumentos.java
│       │   │   ├── EnvioPaquete.java
│       │   │   ├── OrdenEnvio.java
│       │   │   ├── Remitente.java
│       │   │   ├── Resumible.java
│       │   │   └── ValidacionException.java
│       │   ├── repository/
│       │   │   └── OrdenEnvioRepository.java
│       │   └── module-info.java
│       └── resources/
│           ├── css/
│           │   └── estilos.css
│           └── view/
│               ├── MainView.fxml
│               └── FormularioOrdenView.fxml
├── .gitignore
├── pom.xml
└── README.md
```

---

## Decisiones de diseño

1. **¿Por qué `OrdenEnvio` es abstracta y cómo se aprovecha el polimorfismo de `calcularValor()`?**
   `OrdenEnvio` reúne los atributos y validaciones comunes de toda solicitud, pero en el negocio no existe un envío sin tipo. Al declararla `abstract`, `EnvioDocumentos` y `EnvioPaquete` quedan obligadas a implementar `calcularValor()` con su propia tarifa. Así, la `TableView` y el `Repository` pueden calcular valores sobre una colección tipada `List<OrdenEnvio>` sin usar condicionales `instanceof`.
2. **¿Qué papel cumple `Resumible` y dónde se usa?**
   Define el contrato de negocio `obtenerResumen()`, independiente de la jerarquía de herencia. Ambos subtipos lo implementan y devuelven una síntesis legible con sus atributos específicos (kilómetros y prioridad, o tamaño y protección) y el valor calculado. Se utiliza en la vista de detalle de la solicitud.
3. **¿Cómo se representaron los subtipos en la base de datos y por qué?**
   Con una tabla padre `orden_envio` y dos tablas hijas (`envio_documentos` y `envio_paquete`), cuya clave primaria es a la vez clave foránea hacia `orden_envio(codigo)`. Así no hay valores `NULL` en columnas exclusivas de un subtipo y cada atributo conserva sus restricciones `CHECK`.
4. **¿Cómo se inyecta el DAO en el Repository y qué ventaja tiene depender de la interfaz?**
   `OrdenEnvioRepository` recibe las interfaces `OrdenEnvioDAO` y `RemitenteDAO` como parámetros de su constructor. Por eso, ni los controladores ni el Repository conocen detalles de SQL ni de MySQL, lo que facilita las pruebas y el mantenimiento.
5. **¿Dónde y cómo se valida R2, incluida la edición sin contar dos veces la solicitud?**
   En `OrdenEnvioRepository`, que consulta el total de solicitudes del `remitente_codigo` en todos los estados. Al crear, exige `total < 5`. Al editar, si el remitente no cambió, la solicitud no se rechaza por sí misma; si cambió, verifica que el nuevo remitente tenga `total < 5`.
6. **¿Cómo funciona la búsqueda en tiempo real sobre la colección observable?**
   La `ObservableList<OrdenEnvio>` se envuelve en un `FilteredList<OrdenEnvio>`. Un `ChangeListener` sobre `textProperty()` del campo de búsqueda actualiza el predicado en cada pulsación, comparando el código de la orden y el nombre del remitente. No requiere botón ni repite consultas SQL.
7. **¿Cómo se logra el estilo distinto por estado (I2)?**
   Con un `rowFactory` personalizado en la `TableView<OrdenEnvio>`. En cada `TableRow` (que JavaFX recicla) se eliminan las clases de estado anteriores y se asigna la que corresponde al estado actual: `fila-pendiente`, `fila-proceso` o `fila-finalizada`.
8. **¿Qué se declara en `module-info.java` y por qué?**
   Se requieren `javafx.controls`, `javafx.fxml` y `java.sql`. Se abre el paquete `controller` a `javafx.fxml` para la inyección con `@FXML`, y el paquete `model` a `javafx.base` para que `PropertyValueFactory` lea las propiedades en la `TableView`. Además se exporta el paquete `app`.

---

## Créditos

Proyecto desarrollado por **Valentina Sepúlveda** y **Euler Herrera** (sección 007D) para la asignatura **DSY1102 – Programación Orientada a Objetos**. Docente: Ricardo Mauricio Gonzalez.
