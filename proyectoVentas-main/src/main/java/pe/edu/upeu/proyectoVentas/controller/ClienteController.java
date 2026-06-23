package pe.edu.upeu.proyectoVentas.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import pe.edu.upeu.proyectoVentas.components.Toast;
import pe.edu.upeu.proyectoVentas.model.Cliente;
import pe.edu.upeu.proyectoVentas.service.IClienteService;

import java.util.List;

public class ClienteController {

    private final IClienteService clienteService;

    @FXML private TextField txtNombre;
    @FXML private TextField txtDni;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtDireccion;

    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, Long> colId;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colDni;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colCorreo;

    private Long idSeleccionado = null;

    public ClienteController(IClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDni.setCellValueFactory(new PropertyValueFactory<>("dni"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));


        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                idSeleccionado = newSel.getId();
                txtNombre.setText(newSel.getNombre());
                txtDni.setText(newSel.getDni());
                txtTelefono.setText(newSel.getTelefono());
                txtCorreo.setText(newSel.getCorreo());
                txtDireccion.setText(newSel.getDireccion());
            }
        });

        // Autocompletar cuando el DNI pierde el foco o se presiona Enter
        txtDni.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                buscarYAutocompletarCliente();
            }
        });
        txtDni.setOnAction(event -> buscarYAutocompletarCliente());

        cargarTabla();
    }
        //buscar con dni y autocompletar
    private void buscarYAutocompletarCliente() {
        String dni = txtDni.getText().trim();
        if (dni.isEmpty()) return;

        // Si ya está seleccionado un cliente y el DNI coincide, no hacemos nada
        if (idSeleccionado != null) {
            Cliente sel = tblClientes.getSelectionModel().getSelectedItem();
            if (sel != null && dni.equals(sel.getDni())) {
                return;
            }
        }

        List<Cliente> clientes = clienteService.listarTodos();
        Cliente encontrado = clientes.stream()
                .filter(c -> dni.equals(c.getDni()))
                .findFirst()
                .orElse(null);

        if (encontrado != null) {
            idSeleccionado = encontrado.getId();
            txtNombre.setText(encontrado.getNombre());
            txtTelefono.setText(encontrado.getTelefono());
            txtCorreo.setText(encontrado.getCorreo());
            txtDireccion.setText(encontrado.getDireccion());
            tblClientes.getSelectionModel().select(encontrado);
            Toast.showToast(null, "Cliente encontrado y autocompletado", 2000, 500, 500);
        } else {
            // Mostrar aviso si no está registrado y la longitud del dni es coherente
            if (dni.length() >= 8) {
                Toast.showToast(null, "El cliente con DNI/RUC " + dni + " no está registrado", 3000, 500, 500);
            }
        }
    }

    private void cargarTabla() {
        List<Cliente> list = clienteService.listarTodos();
        ObservableList<Cliente> obs = FXCollections.observableArrayList(list);
        tblClientes.setItems(obs);
    }

    @FXML
    public void guardarCliente(ActionEvent event) {
        if (txtNombre.getText().isEmpty() || txtDni.getText().isEmpty()) {
            Toast.showToast(null, "Debe llenar al menos Nombre y DNI", 2000, 500, 500);
            return;
        }

        Cliente cliente = Cliente.builder()
                .id(idSeleccionado)
                .nombre(txtNombre.getText())
                .dni(txtDni.getText())
                .telefono(txtTelefono.getText())
                .correo(txtCorreo.getText())
                .direccion(txtDireccion.getText())
                .build();

        if (idSeleccionado == null) {
            clienteService.registrar(cliente);
            Toast.showToast(null, "Cliente registrado con éxito", 2000, 500, 500);
        } else {
            clienteService.actualizar(cliente);
            Toast.showToast(null, "Cliente actualizado", 2000, 500, 500);
        }
        limpiarCampos(null);
        cargarTabla();
    }

    @FXML
    public void eliminarCliente(ActionEvent event) {
        if (idSeleccionado != null) {
            clienteService.eliminarPorId(idSeleccionado);
            Toast.showToast(null, "Cliente eliminado", 2000, 500, 500);
            limpiarCampos(null);
            cargarTabla();
        }
    }

    @FXML
    public void limpiarCampos(ActionEvent event) {
        idSeleccionado = null;
        txtNombre.clear();
        txtDni.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        txtDireccion.clear();
        tblClientes.getSelectionModel().clearSelection();
    }
}
