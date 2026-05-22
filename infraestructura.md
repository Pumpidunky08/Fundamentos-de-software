# Infraestructura del Proyecto (Arquitectura Limpia)

## 1. Estructura del Proyecto

El proyecto está diseñado bajo los principios de **Arquitectura Limpia (Clean Architecture)** y **Arquitectura Hexagonal (Puertos y Adaptadores)**, garantizando que la lógica de negocio esté completamente aislada de la interfaz de usuario y de los detalles de la base de datos.

La estructura se divide en las siguientes capas y carpetas:

- **Dominio (`domain`)**:
  - **Ubicación:** `src/main/java/co/edu/javeriana/proyecto/domain/`
  - **Responsabilidad:** Contiene las **entidades de negocio** puros (ej. `Libro`, `Usuario`, `Compra`, `CarritoItem`) y las excepciones propias del dominio (ej. `UsuarioBloqueadoException`). No depende de ningún framework ni base de datos.

- **Aplicación (`application`)**:
  - **Ubicación:** `src/main/java/co/edu/javeriana/proyecto/application/`
  - **Responsabilidad:** Contiene la **lógica de negocio** o casos de uso.
  - **Casos de Uso (`usecase`):** Clases que ejecutan acciones específicas del sistema (ej. `PublicarLibroUseCase`, `LoginUsuarioUseCase`).
  - **Puertos de Salida (`port/out`):** Son las **interfaces** que el dominio define para comunicarse con el exterior (ej. `LibroGateway`, `UsuarioGateway`). La lógica de negocio llama a estas interfaces sin saber cómo están implementadas.

- **Infraestructura (`infrastructure`)**:
  - **Ubicación:** `src/main/java/co/edu/javeriana/proyecto/infrastructure/`
  - **Responsabilidad:** Implementa los detalles técnicos (UI y Base de datos).
  - **Adaptadores de Entrada (`adapter/in/ui`):** Aquí se encuentran los **controladores de JavaFX** (ej. `BibliotecaController`, `RegistroController`). Se encargan de interactuar con el usuario y llamar a los Casos de Uso.
  - **Adaptadores de Salida (`adapter/out/persistence`):** Aquí se encuentran las **implementaciones concretas** de las interfaces de los puertos de salida (ej. `JdbcLibroGateway`, `JdbcCompraGateway`). 

- **Base de Datos y Recursos**:
  - **Ubicación:** `src/main/resources/`
  - **Base de Datos H2:** La base de datos es local y embebida (H2 Database). Sus archivos se generan en la raíz del proyecto (`./mylib.mv.db`), pero la inicialización de las tablas ocurre en las clases `Jdbc...Gateway` ubicadas en infraestructura.
  - **Vistas FXML:** Se encuentran en `src/main/resources/views/`.

---

## 2. Patrones de Diseño (GoF) Aplicados

Basándonos en el catálogo de la *Gang of Four (GoF)*, se han aplicado de forma directa o adaptada los siguientes patrones de diseño:

### 2.1. Adapter (Adaptador)
- **¿Por qué se aplicó?:** En la arquitectura hexagonal, el núcleo del dominio define "puertos" (interfaces) que necesitan interactuar con el mundo exterior (bases de datos). El patrón Adapter permite que clases de bases de datos incompatibles con el dominio trabajen juntas.
- **Dónde se encuentra:** Las clases en `infrastructure/adapter/out/persistence/`.
- **Ejemplo en código:** `JdbcLibroGateway` es un adaptador que toma las consultas SQL/JDBC y las adapta para cumplir con la interfaz `LibroGateway` exigida por el dominio.
```java
// Interfaz objetivo (Puerto)
public interface LibroGateway {
    void guardarLibro(Libro libro);
}

// Adaptador concreto
public class JdbcLibroGateway implements LibroGateway {
    @Override
    public void guardarLibro(Libro libro) {
        // Lógica JDBC (PreparedStatement, SQL INSERT...)
    }
}
```

### 2.2. Command (Comando)
- **¿Por qué se aplicó?:** Permite encapsular una solicitud como un objeto, parametrizando los clientes con diferentes peticiones.
- **Dónde se encuentra:** Todos los Casos de Uso en `application/usecase/`.
- **Ejemplo en código:** Cada clase de caso de uso (ej. `RegistrarCompraUseCase`) tiene un único método `ejecutar()`. Encapsula toda la transacción de negocio en un solo comando que el Controlador de UI puede invocar sin conocer los detalles.
```java
public class RegistrarCompraUseCase {
    private final CompraGateway compraGateway;
    // ... constructor ...
    public void ejecutar(Compra compra) {
        compraGateway.registrarCompra(compra);
    }
}
```

### 2.3. Observer (Observador)
- **¿Por qué se aplicó?:** Para reaccionar a los cambios de estado en la interfaz de usuario sin acoplar directamente el modelo de datos con la vista.
- **Dónde se encuentra:** Extensamente en los Controladores JavaFX (`BibliotecaController`, `RegistroController`).
- **Ejemplo en código:** Las listas observables y las propiedades de texto en JavaFX implementan el patrón Observer. En `RegistroController`, el controlador se suscribe (observa) a los cambios en el campo de texto del email para realizar validaciones en tiempo real:
```java
txtEmail.textProperty().addListener((obs, oldVal, newVal) -> {
    if (newVal.isEmpty() || !newVal.contains("@")) {
        lblEmailError.setVisible(true);
    } else {
        lblEmailError.setVisible(false);
    }
});
```

### 2.4. Template Method (Método Plantilla)
- **¿Por qué se aplicó?:** Se necesitaba ejecutar tareas asíncronas para no bloquear la interfaz gráfica al acceder a la base de datos.
- **Dónde se encuentra:** En la comunicación entre la UI y los Casos de Uso a través de la clase `javafx.concurrent.Task`.
- **Ejemplo en código:** La clase `Task<V>` de JavaFX implementa el patrón Template Method. Define el esqueleto del algoritmo de concurrencia en su método `run()` interno, pero delega la lógica específica al método abstracto `call()`, el cual nosotros sobreescribimos.
```java
Task<Void> task = new Task<>() {
    @Override
    protected Void call() throws Exception {
        // Lógica específica definida por nosotros
        registrarUsuarioUseCase.ejecutar(email, password, nombre);
        return null;
    }
};
new Thread(task).start(); // Llama internamente al Template Method
```

### 2.5. Facade (Fachada)
- **¿Por qué se aplicó?:** La vista (`BibliotecaView.fxml`) requiere acceder a múltiples funcionalidades (buscar libros, publicar, ver carrito, comprar). Para no llenar la UI de instanciación y complejidad, se crea una fachada que orquesta estas interacciones.
- **Dónde se encuentra:** `BibliotecaController` actúa como Fachada para todos los casos de uso.
- **Ejemplo en código:** El controlador reúne más de 15 Casos de Uso y expone métodos simples para que los botones interactúen, ocultando la complejidad subyacente.
```java
public class BibliotecaController {
    // Inyección de múltiples Casos de Uso
    private final BuscarLibroUseCase buscarLibroUseCase;
    private final AgregarAlCarritoUseCase agregarAlCarritoUseCase;
    private final PublicarLibroUseCase publicarLibroUseCase;
    // ...
    // Método simple de fachada expuesto al FXML
    @FXML private void toggleView() { ... }
    @FXML private void abrirModalPublicarLibro() { ... }
}
```

---

## 3. Relación entre los Patrones

Los patrones de diseño aplicados no actúan de manera aislada, sino que colaboran estrechamente para dar soporte a la **Arquitectura Limpia**:

1. El **Facade** (`BibliotecaController`) recibe la interacción del usuario. Cuando ocurre un evento (detectado por el **Observer** de JavaFX), el controlador reacciona.
2. El Facade necesita hacer trabajo pesado en segundo plano sin congelar la pantalla, por lo que instancia un **Template Method** (el objeto `Task`) y sobreescribe su método principal.
3. Dentro de ese Template Method, el Facade invoca al patrón **Command** (un Caso de Uso, como `RegistrarCompraUseCase`), delegando la regla de negocio pura.
4. Finalmente, el **Command** necesita persistir los datos, por lo que invoca al puerto (interfaz). En tiempo de ejecución, esta llamada es interceptada por el **Adapter** (ej. `JdbcCompraGateway`), que se encarga de realizar la traducción final hacia la base de datos SQL.
