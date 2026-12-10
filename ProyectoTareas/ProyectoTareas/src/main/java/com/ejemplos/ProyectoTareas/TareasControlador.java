package com.ejemplos.ProyectoTareas;

import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class TareasControlador {

    @Autowired
    private TareaServicio tareaServicio;

    @FXML
    public ListView<Tarea> LstVwListadeTareas;
    @FXML
    public TextField txtFldTitulo;
    @FXML
    public TextArea txtArDescripcion;
    @FXML
    public CheckBox chkBxRealizada;
    @FXML
    public Button btnNuevaTarea;
    @FXML
    public Button btnModificar;
    @FXML
    public Button btnEliminar;
    @FXML
    public Button btnGuardar;
    @FXML
    public Button btnSalir;

    private ObservableList<Tarea> observableList;
    private boolean sincronizandoDesdeServicio = false;

    @FXML
    public void initialize() {
        observableList = FXCollections.observableArrayList();

        if (LstVwListadeTareas == null) {
            System.err.println("Aviso: LstVwListadeTareas es null. Revisa el fx:id del ListView en TareasVista.fxml.");
            return;
        }

        LstVwListadeTareas.setItems(observableList);

        if (tareaServicio != null) {
            sincronizandoDesdeServicio = true;
            try {
                List<Tarea> tareasIniciales = tareaServicio.findAll();
                if (tareasIniciales != null) {
                    observableList.addAll(tareasIniciales);
                }
            } finally {
                sincronizandoDesdeServicio = false;
            }
        }

        observableList.addListener((ListChangeListener<Tarea>) change -> {
            if (sincronizandoDesdeServicio) {
                return;
            }
            while (change.next()) {
                if (change.wasAdded()) {
                    for (Tarea tareaAgregada : change.getAddedSubList()) {
                        if (tareaServicio != null) {
                            tareaServicio.save(tareaAgregada);
                        }
                        System.out.println("Tarea guardada automáticamente: " + tareaAgregada.getTitulo());
                    }
                } else if (change.wasRemoved()) {
                    for (Tarea tareaRemovida : change.getRemoved()) {
                        if (tareaServicio != null) {
                            tareaServicio.delete(tareaRemovida.getId());
                        }
                    }
                    LstVwListadeTareas.getSelectionModel().clearSelection();
                }
            }
        });

        ChangeListener<Tarea> selectionChangeListener = (observable, oldValue, newValue) -> {
            if (newValue != null) {
                txtFldTitulo.setText(newValue.getTitulo());
                txtArDescripcion.setText(newValue.getDescripcion());
                chkBxRealizada.setAllowIndeterminate(false);
                chkBxRealizada.setIndeterminate(false);
                chkBxRealizada.setSelected(newValue.getRealizada());

                txtFldTitulo.setDisable(true);
                txtArDescripcion.setDisable(true);
                chkBxRealizada.setDisable(true);

                btnNuevaTarea.setDisable(false);
                btnModificar.setDisable(false);
                btnEliminar.setDisable(false);
                btnGuardar.setDisable(true);
            } else {
                txtFldTitulo.setText("");
                txtArDescripcion.setText("");
                chkBxRealizada.setAllowIndeterminate(true);
                chkBxRealizada.setIndeterminate(true);

                txtFldTitulo.setDisable(true);
                txtArDescripcion.setDisable(true);
                chkBxRealizada.setDisable(true);

                btnNuevaTarea.setDisable(false);
                btnModificar.setDisable(true);
                btnEliminar.setDisable(true);
                btnGuardar.setDisable(true);
            }
        };

        LstVwListadeTareas.getSelectionModel().selectedItemProperty().addListener(selectionChangeListener);
    }

    @FXML
    public void onActionChkBxRealizada(ActionEvent actionEvent) {
        // Evento del CheckBox
    }

    @FXML
    public void onActionBtnNuevaTarea(ActionEvent actionEvent) {
        onActionNuevaTarea(actionEvent);
    }

    @FXML
    public void onActionNuevaTarea(ActionEvent actionEvent) {
        Tarea nuevaTarea = new Tarea("Nueva tarea", "Descripción de la nueva tarea", false);
        observableList.add(nuevaTarea);
        LstVwListadeTareas.getSelectionModel().select(nuevaTarea);
        LstVwListadeTareas.scrollTo(nuevaTarea);

        txtFldTitulo.setDisable(false);
        txtArDescripcion.setDisable(false);
        chkBxRealizada.setDisable(false);
        txtFldTitulo.requestFocus();

        btnNuevaTarea.setDisable(true);
        btnModificar.setDisable(true);
        btnEliminar.setDisable(true);
        btnGuardar.setDisable(false);
    }

    @FXML
    public void onActionBtnModificar(ActionEvent actionEvent) {
        onActionModificar(actionEvent);
    }

    @FXML
    public void onActionModificar(ActionEvent actionEvent) {
        if (LstVwListadeTareas.getSelectionModel().getSelectedItem() == null) {
            return;
        }
        txtFldTitulo.setDisable(false);
        txtArDescripcion.setDisable(false);
        chkBxRealizada.setDisable(false);
        txtFldTitulo.requestFocus();

        btnNuevaTarea.setDisable(true);
        btnModificar.setDisable(true);
        btnGuardar.setDisable(false);
        btnEliminar.setDisable(true);
    }

    @FXML
    public void onActionBtnEliminar(ActionEvent actionEvent) {
        onActionEliminar(actionEvent);
    }

    @FXML
    public void onActionEliminar(ActionEvent actionEvent) {
        Tarea tareaSeleccionada = LstVwListadeTareas.getSelectionModel().getSelectedItem();
        if (tareaSeleccionada != null && confirmarAccion("Eliminar tarea " + tareaSeleccionada.getTitulo())) {
            observableList.remove(tareaSeleccionada);
        }
    }

    private boolean confirmarAccion(String pregunta) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Por favor confirme la acción");
        alert.setHeaderText("¿" + pregunta + "?");
        alert.setContentText("Elige tu respuesta.");
        Optional<ButtonType> resp = alert.showAndWait();
        return resp.isPresent() && resp.get() == ButtonType.OK;
    }

    @FXML
    public void onActionBtnGuardar(ActionEvent actionEvent) {
        onActionGuardar(actionEvent);
    }

    @FXML
    public void onActionGuardar(ActionEvent actionEvent) {
        Tarea tareaSeleccionada = LstVwListadeTareas.getSelectionModel().getSelectedItem();
        if (tareaSeleccionada == null) {
            return;
        }

        tareaSeleccionada.setTitulo(txtFldTitulo.getText());
        tareaSeleccionada.setDescripcion(txtArDescripcion.getText());
        tareaSeleccionada.setRealizada(chkBxRealizada.isSelected());

        if (tareaServicio != null) {
            tareaServicio.update(tareaSeleccionada.getId(), tareaSeleccionada);
        }

        btnGuardar.setDisable(true);
        reseleccionar();
    }

    public void reseleccionar() {
        int selectedIndex = LstVwListadeTareas.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            LstVwListadeTareas.getSelectionModel().clearSelection();
            LstVwListadeTareas.getSelectionModel().select(selectedIndex);
            LstVwListadeTareas.refresh();
        } else {
            LstVwListadeTareas.getSelectionModel().clearSelection();
        }
    }

    @FXML
    public void onActionBtnSalir(ActionEvent actionEvent) {
        onActionSalir(actionEvent);
    }

    @FXML
    public void onActionSalir(ActionEvent actionEvent) {
        if (actionEvent != null && actionEvent.getSource() instanceof Node node && node.getScene() != null) {
            if (node.getScene().getWindow() instanceof Stage stage) {
                WindowEvent closeEvent = new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST);
                stage.fireEvent(closeEvent);
            }
        }
    }
}