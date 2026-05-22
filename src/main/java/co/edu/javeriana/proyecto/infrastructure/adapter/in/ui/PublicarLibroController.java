package co.edu.javeriana.proyecto.infrastructure.adapter.in.ui;

import co.edu.javeriana.proyecto.application.usecase.PublicarLibroUseCase;
import co.edu.javeriana.proyecto.domain.Libro;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class PublicarLibroController {

    @FXML private TextField txtTitulo;
    @FXML private TextField txtAutor;
    @FXML private ComboBox<String> cmbCategoria;
    @FXML private TextField txtPrecio;
    @FXML private Button btnSeleccionarPdf;
    @FXML private Label lblNombreArchivo;
    @FXML private Label lblMensaje;
    @FXML private Button btnPublicar;

    private final PublicarLibroUseCase publicarLibroUseCase;
    private File archivoPdfSeleccionado;

    public PublicarLibroController(PublicarLibroUseCase publicarLibroUseCase) {
        this.publicarLibroUseCase = publicarLibroUseCase;
    }

    @FXML
    public void initialize() {
        // Cargar algunas categorías de ejemplo o podrías obtenerlas del UseCase si quisieras
        cmbCategoria.setItems(FXCollections.observableArrayList(
            "Ingenieria de Software", "Arquitectura", "Programacion", "Ciencias de la Computacion", "Literatura", "Historia", "General"
        ));
        cmbCategoria.getSelectionModel().selectFirst();

        btnSeleccionarPdf.setOnAction(e -> seleccionarArchivo());
        btnPublicar.setOnAction(e -> publicarLibro());
    }

    private void seleccionarArchivo() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar archivo PDF del libro");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos PDF", "*.pdf"));
        
        Stage stage = (Stage) btnSeleccionarPdf.getScene().getWindow();
        File archivo = fileChooser.showOpenDialog(stage);
        
        if (archivo != null) {
            this.archivoPdfSeleccionado = archivo;
            lblNombreArchivo.setText(archivo.getName());
            lblNombreArchivo.setTextFill(Color.web("#86efac"));
        }
    }

    private void publicarLibro() {
        String titulo = txtTitulo.getText().trim();
        String autor = txtAutor.getText().trim();
        String categoria = cmbCategoria.getValue();
        String precioText = txtPrecio.getText().trim();

        if (titulo.isEmpty() || autor.isEmpty() || precioText.isEmpty()) {
            mostrarMensaje("Por favor, completa todos los campos de texto.", Color.web("#fca5a5"));
            return;
        }

        double precio = 0;
        try {
            precio = Double.parseDouble(precioText);
            if (precio < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            mostrarMensaje("El precio debe ser un número válido y positivo.", Color.web("#fca5a5"));
            return;
        }

        if (archivoPdfSeleccionado == null) {
            mostrarMensaje("Por favor, selecciona el archivo PDF del libro.", Color.web("#fca5a5"));
            return;
        }

        btnPublicar.setDisable(true);
        mostrarMensaje("Subiendo libro...", Color.web("#93c5fd"));

        try {
            // Guardar PDF en src/main/resources/books
            String destDir = "src/main/resources/books/";
            File dir = new File(destDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // Nombre de archivo seguro
            String safeFileName = titulo.replaceAll("[^a-zA-Z0-9.-]", "_") + ".pdf";
            Path destinoPath = Paths.get(destDir, safeFileName);
            Files.copy(archivoPdfSeleccionado.toPath(), destinoPath, StandardCopyOption.REPLACE_EXISTING);

            // Guardar en base de datos
            Libro libroCreado = publicarLibroUseCase.ejecutar(titulo, autor, categoria, precio, destDir + safeFileName);

            // Mostrar mensaje de éxito
            mostrarMensaje("Libro guardado localmente.", Color.web("#86efac"));
            
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Publicar Libro");
            alert.setHeaderText("¡Libro subido con éxito!");
            alert.setContentText("El libro está en espera de aprobación por el administrador.");
            alert.showAndWait();

            // Cerrar modal
            Stage stage = (Stage) btnPublicar.getScene().getWindow();
            stage.close();

        } catch (IOException ex) {
            ex.printStackTrace();
            mostrarMensaje("Error al copiar el archivo PDF.", Color.web("#fca5a5"));
            btnPublicar.setDisable(false);
        } catch (Exception ex) {
            ex.printStackTrace();
            mostrarMensaje("Ocurrió un error al publicar el libro.", Color.web("#fca5a5"));
            btnPublicar.setDisable(false);
        }
    }

    private void mostrarMensaje(String mensaje, Color color) {
        lblMensaje.setText(mensaje);
        lblMensaje.setTextFill(color);
        lblMensaje.setVisible(true);
        lblMensaje.setManaged(true);
    }
}
