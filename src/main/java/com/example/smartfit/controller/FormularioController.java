package com.example.smartfit.controller;

import java.sql.SQLException;

import com.example.smartfit.model.Membresia;
import com.example.smartfit.model.PlanBlack;
import com.example.smartfit.repository.MembresiaRepository;
import com.example.smartfit.model.Socio;
import com.example.smartfit.model.PlanSmart;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class FormularioController {
    @FXML private TextField txtCodigo, txtRutSocio, txtNombreSocio, txtTelefonoSocio, txtInvitados, txtSede, txtMatricula;
    @FXML private ComboBox<String> cmbTipo, cmbEstado;
    @FXML private ComboBox<Socio> cmbSocioExistente;
    @FXML private CheckBox chkNuevoSocio, chkMasaje;

    private MembresiaRepository repository;
    private Membresia membresiaEnEdicion;

    public void inicializarDatos(MembresiaRepository repo, Membresia editar) {
        this.repository = repo;
        this.membresiaEnEdicion = editar;

        cmbTipo.setItems(FXCollections.observableArrayList("BLACK", "SMART"));
        cmbEstado.setItems(FXCollections.observableArrayList("Pendiente", "Activa", "Congelada", "Vencida"));

        try {
            cmbSocioExistente.setItems(FXCollections.observableArrayList(repo.obtenerSocios()));
        } catch (SQLException e) {
            mostrarError("Error cargando socios: " + e.getMessage());
        }

        if (editar == null) {
            cmbEstado.setValue("Pendiente");
            cmbEstado.setDisable(true);
        } else {
            txtCodigo.setText(editar.getCodigo());
            txtCodigo.setDisable(true);
            cmbTipo.setValue(editar.getTipoPlan());
            cmbTipo.setDisable(true);
            cmbEstado.setValue(editar.getEstado());
            cmbSocioExistente.setValue(editar.getSocio());
            alternarCamposTipo();

            if (editar instanceof PlanBlack pb) {
                txtInvitados.setText(String.valueOf(pb.getInvitadoMes()));
                chkMasaje.setSelected(pb.isAccesoMasaje());
            } else if (editar instanceof PlanSmart ps) {
                txtSede.setText(ps.getSedeUnica());
                txtMatricula.setText(String.valueOf(ps.getMatriculaAnual()));
            }
        }
    }

    @FXML
    private void alternarCamposTipo() {
        boolean esBlack = "BLACK".equals(cmbTipo.getValue());
        boolean esSmart = "SMART".equals(cmbTipo.getValue());

        txtInvitados.setDisable(!esBlack);
        chkMasaje.setDisable(!esBlack);

        txtSede.setDisable(!esSmart);
        txtMatricula.setDisable(!esSmart);
    }

    @FXML
    private void alternarModoSocio() {
        boolean nuevo = chkNuevoSocio.isSelected();
        cmbSocioExistente.setDisable(nuevo);
        txtRutSocio.setDisable(!nuevo);
        txtNombreSocio.setDisable(!nuevo);
        txtTelefonoSocio.setDisable(!nuevo);
    }

    @FXML
    private void guardar() {
        try {
            String codigo = txtCodigo.getText().trim().toUpperCase();
            if (!codigo.matches("^SMF-\\d{4}$")) {
                throw new IllegalArgumentException("El código debe tener formato SMF-0000 (Ej: SMF-1024).");
            }
            if (cmbTipo.getValue() == null) {
                throw new IllegalArgumentException("Debes seleccionar un tipo de plan (BLACK o SMART).");
            }

            Socio socioSeleccionado;
            boolean esSocioNuevo = chkNuevoSocio.isSelected();
            if (esSocioNuevo) {
                String rut = txtRutSocio.getText().trim();
                String nombre = txtNombreSocio.getText().trim();
                String fono = txtTelefonoSocio.getText().trim();
                if (rut.isEmpty() || nombre.isEmpty() || !fono.matches("^\\d{9}$")) {
                    throw new IllegalArgumentException("Completa RUT, nombre y un teléfono válido de 9 dígitos.");
                }
                socioSeleccionado = new Socio(rut, nombre, fono);
            } else {
                socioSeleccionado = cmbSocioExistente.getValue();
                if (socioSeleccionado == null) {
                    throw new IllegalArgumentException("Debes seleccionar un socio existente.");
                }
            }

            Membresia nuevaMembresia;
            if ("BLACK".equals(cmbTipo.getValue())) {
                int invitados = Integer.parseInt(txtInvitados.getText().trim());
                if (invitados < 0 || invitados > 5) {
                    throw new IllegalArgumentException("La cantidad de invitados debe estar entre 0 y 5.");
                }
                nuevaMembresia = new PlanBlack(codigo, cmbEstado.getValue(), socioSeleccionado, invitados, chkMasaje.isSelected());
            } else {
                String sede = txtSede.getText().trim();
                double matricula = Double.parseDouble(txtMatricula.getText().trim());
                if (sede.isEmpty() || matricula < 0) {
                    throw new IllegalArgumentException("Ingresa una sede válida y una matrícula mayor o igual a 0.");
                }
                nuevaMembresia = new PlanSmart(codigo, cmbEstado.getValue(), socioSeleccionado, sede, matricula);
            }

            if (membresiaEnEdicion == null) {
                repository.registrar(nuevaMembresia, esSocioNuevo);
            } else {
                repository.modificar(nuevaMembresia);
            }
            cerrarVentana();

        } catch (NumberFormatException e) {
            mostrarError("Error de formato numérico: revisa invitados o matrícula.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error al guardar en BD (¿Código duplicado?): " + e.getMessage());
        }
    }

    @FXML
    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Validación");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
