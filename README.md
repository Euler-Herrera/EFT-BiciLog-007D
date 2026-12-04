# EFT-BiciLog-007D
Evaluación Final Transversal - Caso 25 BiciLog (Sección 007D)

## Descripcion del proyecto

BiciLog es una aplicación de escritorio en Java y JavaFX con persistencia en MySQL destinada a gestionar solicitudes de envío (documentos y paquetes) y los datos de quien las realiza.

El diseño y la operación del sistema consideran los lineamientos del Caso 25, entre ellos:
- **Control de solicitudes (R2)**: gestión de órdenes bajo el límite establecido de hasta 5 solicitudes.
- **Identificación visual por estado (I2)**: diferenciación clara de estados en la interfaz mediante estilos CSS y componentes JavaFX.
## Estructura del repositorio

- `sql/` — Scripts de base de datos.
- `src/main/java/cl/duoc/bicilog/`
    - `controller/` — Controladores de la vista (`OrdenEnvioController`).
    - `model/` — Entidades y tipos de envío (`OrdenEnvio`, `EnvioDocumentos`, `EnvioPaquete`, `Remitente`, `Resumible`).
    - `dao/` y `repository/` — Capa de acceso a datos y repositorios.
    - `util/` — Conexión a base de datos (`ConexionDB`) y clases de inicio (`Launcher`, `MainApp`).
- `src/main/resources/cl/duoc/bicilog/`
    - `vista_principal.fxml` — Definición de la interfaz principal.
    - `estilos.css` — Reglas visuales y estados de la interfaz.
- `pom.xml` — Dependencias y configuración Maven.

## Requisitos y ejecución

1. Configurar y cargar la base de datos MySQL según los scripts de `sql/` y los parámetros de `ConexionDB`.
2. Contar con **JDK 21** y resolver dependencias con **Maven**.
3. Ejecutar la aplicación desde `Launcher` (o `MainApp`).