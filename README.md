# BiciLog

**Sistema de gestión de servicio de transporte en bicicleta**

Aplicación de escritorio desarrollada en Java 21 y JavaFX bajo arquitectura Modelo-Vista-Controlador (MVC) y patrón DAO/Repository para registrar, consultar, buscar en tiempo real, editar y eliminar solicitudes de envío de documentos y de paquetes, calcular su valor en pesos chilenos y persistir los datos en MySQL.

![Java](https://img.shields.io/badge/Java-21-1E3A5F)
![JavaFX](https://img.shields.io/badge/JavaFX-MVC-EA580C)
![Maven](https://img.shields.io/badge/Maven-build-0F172A)
![MySQL](https://img.shields.io/badge/MySQL-8.0%2B-0284C7)

> Proyecto académico de **DSY1102 – Programación Orientada a Objetos** (Evaluación Final Transversal 2026-2, Sección **007D**).
> Todos los datos utilizados son ficticios y la aplicación opera de forma local sin servicios externos.

---

## Contexto del problema

**BiciLog** es un servicio ficticio de transporte en bicicleta que gestiona solicitudes de **envío de documentos** y **envío de paquetes**. Anteriormente administraba sus registros en planillas manuales, lo que generaba códigos duplicados, errores de cálculo y dificultades de seguimiento operativo.

La aplicación reemplaza las planillas permitiendo:

- Registrar solicitudes asociadas a un remitente (existente o creado en el mismo flujo), asegurando códigos únicos (`ENV-0000` y `ENT-0000`).
- Calcular automáticamente el costo total en pesos chilenos (CLP) de forma polimórfica según el subtipo de envío.
- Listar, filtrar dinámicamente en tiempo real, editar (con código inmutable) y eliminar solicitudes previa confirmación.
- Validar las reglas de negocio del caso, incluyendo el límite máximo de 5 solicitudes por remitente (**variante R2**) y la diferenciación visual por estado en la tabla (**variante I2**).
- Persistir toda la información de manera relacional en **MySQL** mediante JDBC y sentencias parametrizadas.

---

## Equipo

| Integrante | Usuario de GitHub | Áreas principales |
|---|---|---|
| Valentina Sepúlveda | [@valentsepulvedaa-svg](https://github.com/valentsepulvedaa-svg) | Modelo OOP, arquitectura DAO/Repository, vistas JavaFX/CSS y documentación |
| Euler Herrera | [@Euler-Herrera](https://github.com/Euler-Herrera) | Configuración inicial del repositorio, estructura base y apoyo en persistencia |

- **Sección:** 007D
- **Docente:** [COMPLETAR]
- **Variantes asignadas:** `R2` (máximo 5 solicitudes por remitente) e `I2` (estilo visual diferenciado por estado en filas de tabla)
- **Repositorio público:** https://github.com/Euler-Herrera/EFT-BiciLog-007D

---

## Reglas de negocio (C1 a C8 y variantes)

### Tipos de solicitud y cálculo del valor

`OrdenEnvio` es la clase abstracta base con los atributos comunes: `codigo`, `descripcion`, `cantidadEnvios`, `estado` y la referencia a `Remitente`. Cada subtipo incorpora dos atributos propios, redefine `calcularValor()` e implementa la interfaz de negocio `Resumible` (`obtenerResumen()`).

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

- **Remitente (`C4`):** código único con formato `ENT-0000` (ej. `ENT-0001`), nombre ficticio obligatorio y correo ficticio obligatorio con formato válido. Relación `1:N` (un remitente puede tener cero o muchas solicitudes; cada solicitud pertenece a exactamente un remitente).
- **Código de solicitud (`C5`):** formato `ENV-0000` (ej. `ENV-0001`, `ENV-0025`), único entre ambos subtipos e inmutable tras su registro.
- **Estados (`C6`):** `Pendiente`, `En proceso` y `Finalizada`. Toda solicitud nueva inicia en `Pendiente`; se permite cambiar entre los tres estados válidos sin exigir orden secuencial ni bloqueo final.
- **Validaciones (`C7`):** descripción y datos de remitente no vacíos; `cantidadEnvios` entre `1` y `100`; rangos y opciones válidas según el subtipo; código válido y no duplicado. Los errores se rechazan mediante excepciones específicas (`ValidacionException`, `PersistenciaException`) con mensajes descriptivos al usuario.
- **Variante `R2`:** máximo **5 solicitudes por remitente** contando todos los estados. Si se intenta registrar una sexta solicitud para el mismo remitente, se rechaza con un mensaje explicativo. Durante la edición, si se mantiene el mismo remitente no se vuelve a penalizar la solicitud actual; si se reasigna a otro remitente, se valida que el destinatario tenga menos de 5 solicitudes.
- **Variante `I2`:** cada fila de la `TableView` aplica una clase de estilo CSS distinta según el estado de la orden (`Pendiente`, `En proceso` o `Finalizada`).

---

## Arquitectura

La aplicación sigue el patrón **Modelo-Vista-Controlador (MVC)** desacoplado de la persistencia mediante **DAO / Repository**:

- Las vistas (`FXML` + `CSS`) capturan la interacción del usuario y delegan eventos a los controladores.
- Los controladores (`MainController`, `FormularioOrdenController`) gestionan validaciones de entrada, navegación entre ventanas y actualización de la `ObservableList`, comunicándose **únicamente** con `OrdenEnvioRepository`.
- `OrdenEnvioRepository` centraliza las operaciones de negocio (como el conteo de solicitudes por remitente para `R2` y las búsquedas sobrecargadas) y depende exclusivamente de las interfaces `OrdenEnvioDAO` y `RemitenteDAO`, recibiendo las implementaciones concretas por inyección en su constructor.
- Las clases JDBC (`OrdenEnvioMySQLDAO`, `RemitenteMySQLDAO`) y `ConexionMySQL` encapsulan todo el acceso a MySQL mediante `PreparedStatement` y cierre seguro de recursos.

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

- **Motor:** MySQL 8.0.16 o superior (requerido para la aplicación nativa de restricciones `CHECK`).
- **Modelo entidad-relación:** `database/MER_BiciLog.png`
- **Script de creación y datos ficticios:** `database/bicilog.sql`
- **Representación de los subtipos y justificación:** Se aplica **herencia mediante tablas por subtipo (Class Table Inheritance / 3FN)**:
  - `remitente` almacena los datos de las entidades remitentes (`codigo` PK `ENT-0000`, `nombre`, `correo`).
  - `orden_envio` almacena los atributos comunes (`codigo` PK `ENV-0000`, `tipo`, `descripcion`, `cantidad_envios`, `estado`, `remitente_codigo` FK).
  - `envio_documentos` (`orden_codigo` PK/FK, `kilometros`, `prioridad`) y `envio_paquete` (`orden_codigo` PK/FK, `tamano`, `proteccion`) almacenan exclusivamente los atributos específicos de cada subtipo con `ON DELETE CASCADE`, evitando columnas nulas y garantizando Tercera Forma Normal (3FN).
- **Configuración de la conexión:** Centralizada en `database.ConexionMySQL` conectando a `jdbc:mysql://localhost:3306/bicilog_db` con el usuario dedicado `alumno_java` (privilegios restringidos a `SELECT`, `INSERT`, `UPDATE`, `DELETE`), creado en el script SQL.

---

## Cómo ejecutar

### Requisitos

- **JDK 21**
- **Apache Maven 3.9+**
- **MySQL Server 8.0+** (con el script `database/bicilog.sql` ejecutado previamente)

### Pasos de ejecución

1. **Preparar la base de datos:** Ejecutar `database/bicilog.sql` en MySQL Workbench o cliente MySQL para crear la base `bicilog_db`, el usuario `alumno_java`, las tablas y los datos iniciales de prueba.
2. **Clonar el repositorio:**
   ```bash
   git clone [https://github.com/Euler-Herrera/EFT-BiciLog-007D.git](https://github.com/Euler-Herrera/EFT-BiciLog-007D.git)
   cd EFT-BiciLog-007D
   ```
3. **Compilar y ejecutar con Maven:**
   ```bash
   mvn clean javafx:run
   ```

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
   `OrdenEnvio` concentra los atributos y validaciones comunes de toda solicitud, pero no existe un envío genérico sin subtipo en el negocio. Declararla `abstract` obliga a `EnvioDocumentos` y `EnvioPaquete` a implementar `calcularValor()` con su propia tarifa, permitiendo que la `TableView` y el `Repository` calculen totales sobre una colección tipada `List<OrdenEnvio>` sin condicionales `instanceof`.
2. **¿Qué papel cumple `Resumible` y dónde se usa?**
   Define el contrato de negocio `obtenerResumen()` desacoplado de la jerarquía de herencia. Ambos subtipos lo implementan devolviendo una síntesis legible con sus atributos específicos (kilómetros/prioridad o tamaño/protección) y el valor calculado, utilizado en la vista de detalle de la solicitud.
3. **¿Cómo se representaron los subtipos en la base de datos y por qué?**
   Mediante una tabla padre `orden_envio` y dos tablas hijas (`envio_documentos` y `envio_paquete`) cuya clave primaria es simultáneamente clave foránea hacia `orden_envio(codigo)`. Esto evita valores `NULL` en columnas exclusivas de un subtipo y conserva restricciones `CHECK` estrictas por cada atributo.
4. **¿Cómo se inyecta el DAO en el Repository y qué ventaja tiene depender de la interfaz?**
   `OrdenEnvioRepository` recibe las interfaces `OrdenEnvioDAO` y `RemitenteDAO` por parámetro en su constructor. Así, el controlador y el repositorio no conocen detalles de SQL ni de MySQL, facilitando pruebas y mantenimiento.
5. **¿Dónde y cómo se valida R2, incluida la edición sin contar dos veces la solicitud?**
   En `OrdenEnvioRepository`, consultando el total de solicitudes asociadas al `remitente_codigo` en todos los estados. Al crear, se exige `total < 5`; al editar, si el `remitente_codigo` no cambió respecto a la orden original, no se rechaza por sí misma, y si cambió al de otro remitente, se verifica que el nuevo remitente tenga `total < 5`.
6. **¿Cómo funciona la búsqueda en tiempo real sobre la colección observable?**
   Se envuelve la `ObservableList<OrdenEnvio>` en un `FilteredList<OrdenEnvio>` vinculado mediante un `ChangeListener` a la propiedad `textProperty()` del campo de búsqueda. Cada pulsación actualiza el predicado comparando código de orden o nombre del remitente sin necesidad de botón ni consultas SQL repetitivas.
7. **¿Cómo se logra el estilo distinto por estado (I2)?**
   Configurando un `rowFactory` personalizado sobre la `TableView<OrdenEnvio>` que limpia clases CSS previas de estado en cada `TableRow` reciclada y asigna una clase CSS propia (`fila-pendiente`, `fila-proceso`, `fila-finalizada`) según `item.getEstado()`.
8. **¿Qué se declara en `module-info.java` y por qué?**
   Se requieren `javafx.controls`, `javafx.fxml` y `java.sql`; se abre (`opens`) el paquete `controller` a `javafx.fxml` para la inyección `@FXML` y el paquete `model` a `javafx.base` para que `PropertyValueFactory` lea las propiedades en la `TableView`, además de exportar (`exports`) el paquete `app`.

---

## Créditos

Proyecto desarrollado por **Valentina Sepúlveda** y **Euler Herrera** (Sección **007D**) para la asignatura **DSY1102 – Programación Orientada a Objetos** (EFT 2026-2). Docente: **[COMPLETAR]**.
