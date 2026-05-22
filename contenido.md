# Guía de Sustentación del Proyecto - OpenLib Market

Esta guía está diseñada para ser utilizada durante la exposición del proyecto, permitiendo explicar de manera clara y estructurada los aspectos técnicos, funcionales y arquitectónicos del sistema.

---

## 1. Visión General del Proyecto

**OpenLib Market** es una plataforma de biblioteca y tienda virtual orientada a facilitar la compra y publicación de libros. El objetivo del sistema es brindar una interfaz atractiva y fácil de utilizar en la cual los usuarios puedan registrarse, explorar tendencias, recibir recomendaciones personalizadas, gestionar un carrito de compras interactivo y hasta subir sus propios libros al catálogo. Todo esto garantizando una altísima calidad de software en su núcleo interno.

---

## 2. Arquitectura Utilizada

El proyecto fue desarrollado utilizando el patrón arquitectónico de **Arquitectura Limpia (Clean Architecture)** en combinación con la **Arquitectura Hexagonal (Puertos y Adaptadores)**. 

> [!IMPORTANT]
> El principio fundamental de esta arquitectura es la **Regla de Dependencia**: el código fuente solo puede apuntar hacia adentro, hacia el núcleo de dominio. Las entidades de negocio no saben absolutamente nada sobre JavaFX, bases de datos o librerías externas.

Esto nos permite un sistema **altamente testeable, mantenible y desacoplado**. Si el día de mañana se quiere cambiar JavaFX por una interfaz web, o cambiar la base de datos a PostgreSQL, la lógica de negocio se mantendrá **intacta**.

---

## 3. Explicación de las Capas

El código está estructurado en tres grandes capas concéntricas:

1. **Capa de Dominio (El Núcleo):** 
   Contiene las entidades puras de Java (`Libro`, `Usuario`, `Compra`). Aquí se definen las reglas de negocio base. No importa ninguna librería externa.
2. **Capa de Aplicación:** 
   Contiene los Casos de Uso (`PublicarLibroUseCase`, `RegistrarCompraUseCase`). Representan lo que el sistema "sabe hacer". Se comunican con el exterior mediante "Puertos" (Interfaces Java puras).
3. **Capa de Infraestructura (El Borde):**
   Donde habitan los frameworks. 
   - *Adaptadores de Entrada (UI):* Los controladores de JavaFX que atienden las acciones del usuario.
   - *Adaptadores de Salida (Persistencia):* Clases que se conectan por JDBC a la base de datos y cumplen el contrato definido por los puertos de la capa de aplicación.

---

## 4. Tecnologías y Base de Datos

- **Lenguaje:** Java 21.
- **Interfaz Gráfica:** JavaFX, utilizando FXML para estructurar las vistas y CSS nativo para el estilado moderno.
- **Base de Datos:** **H2 Database**, configurada en modo embebido local. No se requiere de un servidor externo para probar la aplicación, ya que los archivos de base de datos se crean de forma automática junto al código.
- **Gestor de Dependencias:** Maven.
- **Generación de Reportes:** Se utiliza `ITextPDF` para la generación automática de facturas en PDF tras las compras.

---

## 5. ¿Qué se hizo? (Funcionalidades Implementadas)

Durante el ciclo de desarrollo se implementaron módulos completos y robustos:
- **Gestión de Usuarios:** Registro seguro y login en tiempo real, cambio de contraseñas.
- **Catálogo Inteligente:** Buscador en tiempo real, sección de "Tendencias" que destaca los libros más populares en base a los clics del usuario.
- **Recomendaciones Algorítmicas:** Módulo que recomienda libros cruzando el historial de compras del usuario y filtrado colaborativo ("Usuarios que compraron este libro también compraron...").
- **Flujo de Compras Integral:** Un carrito de compras dinámico, proceso de Checkout fluido y generación automática de la factura en PDF.
- **Publicación de Libros:** Posibilidad de que los usuarios se conviertan en autores, permitiéndoles subir sus propios libros en PDF, los cuales quedan con el estado de *PENDING_APPROVAL* en la base de datos hasta revisión del administrador.

---

## 6. Resumen de Patrones de Diseño Implementados

Hemos sustentado nuestra arquitectura usando 5 patrones principales del *Gang of Four (GoF)*:

1. **Adapter (Adaptador):** Usado para conectar nuestra limpia capa de aplicación con el duro entorno SQL (`JdbcLibroGateway`).
2. **Command (Comando):** Empaquetamos cada acción del usuario en un caso de uso específico y único (ej. `AgregarAlCarritoUseCase`).
3. **Observer (Observador):** Utilizado intensivamente por JavaFX (`ObservableList`, `textProperty().addListener`) para hacer que la interfaz reaccione en tiempo real sin recargar pantallas.
4. **Template Method (Método Plantilla):** Usamos la clase `Task<V>` de JavaFX para aislar la concurrencia. JavaFX define el algoritmo de ejecución concurrente y nosotros sobreescribimos el paso vital `call()`.
5. **Facade (Fachada):** Nuestro `BibliotecaController` toma los 16 casos de uso del sistema y expone métodos simples a la vista FXML, ocultando la complejidad del enrutamiento subyacente.

---

## 7. Conclusión para la Exposición

> *"OpenLib Market no es solo una interfaz bonita. Es la demostración práctica de que construir software con Arquitectura Limpia y patrones GoF desde el inicio garantiza que el sistema pueda crecer, escalar e incorporar nuevas funcionalidades—como la reciente función de publicar libros—de una manera ágil, sin tocar código que ya funciona y minimizando los errores en producción. Hemos demostrado buenas prácticas de ingeniería de software."*
