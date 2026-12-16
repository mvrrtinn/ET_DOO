package com.example.smartfit.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.Optional;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import com.example.smartfit.DAO.MembresiaMySQLDAO;
import com.example.smartfit.model.Membresia;
import com.example.smartfit.repository.MembresiaRepository;




public class PrincipalController implements Initializable {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Membresia> tablaMembresias;
    @FXML private TableColumn<Membresia, String> colCodigo;
    @FXML private TableColumn<Membresia, String> colTipo;
    @FXML private TableColumn<Membresia, String> colSocio;
    @FXML private TableColumn<Membresia, String> colEstado;
    @FXML private TableColumn<Membresia, Double> colCosto;

    private final MembresiaRepository repository = new MembresiaRepository(new MembresiaMySQLDAO());
    private final ObservableList<Membresia> listaMaster = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoPlan"));
        colSocio.setCellValueFactory(new PropertyValueFactory<>("nombreSocio"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colCosto.setCellValueFactory(new PropertyValueFactory<>("costoMensual"));

        configurarFiltroTiempoReal();
        cargarDatosDesdeBD();
    }

    public void cargarDatosDesdeBD() {
        try {
            listaMaster.setAll(repository.obtenerTodas());
        } catch (SQLException e) {
            mostrarAlerta("Error de Base de Datos", "No se pudieron cargar los datos: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void configurarFiltroTiempoReal() {
        FilteredList<Membresia> listaFiltrada = new FilteredList<>(listaMaster, p -> true);

        txtBuscar.textProperty().addListener((obs, valorAnterior, valorNuevo) -> {
            listaFiltrada.setPredicate(m -> {
                if (valorNuevo == null || valorNuevo.isBlank()) return true;
                String filtro = valorNuevo.toLowerCase();
                return m.getCodigo().toLowerCase().contains(filtro) ||
                        m.getNombreSocio().toLowerCase().contains(filtro);
            });
        });

        tablaMembresias.setItems(listaFiltrada);
    }

    @FXML
    private void abrirFormularioNuevo() {
        abrirVentanaSecundaria(null);
    }

    @FXML
    private void abrirFormularioEditar() {
        Membresia seleccionada = tablaMembresias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Selección requerida", "Selecciona una membresía de la tabla para editar.", Alert.AlertType.WARNING);
            return;
        }
        abrirVentanaSecundaria(seleccionada);
    }

    private void abrirVentanaSecundaria(Membresia membresiaEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/smartfit/formulario-view.fxml"));
            Parent root = loader.load();

            FormularioController ctrl = loader.getController();
            ctrl.inicializarDatos(repository, membresiaEditar);

            Stage stage = new Stage();
            stage.setTitle(membresiaEditar == null ? "Registrar Membresía" : "Editar Membresía");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            cargarDatosDesdeBD();
        } catch (IOException e) {
            mostrarAlerta("Error", "No se pudo abrir el formulario: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void eliminarMembresia() {
        Membresia seleccionada = tablaMembresias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Selección requerida", "Selecciona una membresía para eliminar.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar la membresía " + seleccionada.getCodigo() + "?");
        Optional<ButtonType> res = confirm.showAndWait();

        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                if (repository.borrar(seleccionada.getCodigo())) {
                    cargarDatosDesdeBD();
                }
            } catch (SQLException e) {
                mostrarAlerta("Error SQL", "No se pudo eliminar: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private void mostrarAlerta(String titulo, String msg, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
