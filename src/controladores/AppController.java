
package controladores;

import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import modelo.ItemCarrito;
import modelo.Producto;


public class AppController implements Initializable {

    
    @FXML
    private TextField txtCantidad;
    
    @FXML
    private ListView<String> lvCarrito;
    
    @FXML
    private TableView<Producto> tvProductos; 
    @FXML
    private TableColumn<Producto,String> colNombre;  
    @FXML
    private TableColumn<Producto,Double> colPrecio;  
    @FXML
    private TableColumn<Producto,Integer> colStock;
       
    private List<Producto> listaProductos;
    
    private List<ItemCarrito> carrito;

    
    @FXML
    public void agregarProducto(){
       Producto producto = tvProductos.getSelectionModel().getSelectedItem();
       
       if (producto == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("ATENCIÓN");
            alert.setHeaderText(null);
            alert.setContentText("Debe seleccionar un producto.");
            alert.showAndWait();
            return;
        }
       
        int cantidad;

        try {
            cantidad = Integer.parseInt(txtCantidad.getText());
        } catch (NumberFormatException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("ERROR");
            alert.setHeaderText(null);
            alert.setContentText("Ingrese un número válido.");
            alert.showAndWait();
            return;
        }
        
        if (cantidad <= 0) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("ATENCIÓN");
            alert.setHeaderText(null);
            alert.setContentText("La cantidad DEBE ser mayor a 0.");
            alert.showAndWait();
            return;
        }
        
        if (cantidad > producto.getStock()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("ATENCIÓN");
            alert.setHeaderText(null);
            alert.setContentText("No puede agregar este producto(stock insuficiente).");
            alert.showAndWait();
            return;
        }
        
        ItemCarrito item = new ItemCarrito(producto, cantidad);
        carrito.add(item);
        
        actualizarCarrito();
    }
    
    public void actualizarCarrito() {
    lvCarrito.getItems().clear();
    for (ItemCarrito item : carrito) {
        lvCarrito.getItems().add(item.getProducto().getNombre() + " x " + item.getCantidad());
    }
    }
    
    @FXML
    public void confirmarCompra(){
        if(carrito.isEmpty()){
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("ATENCIÓN");
            alert.setHeaderText(null);
            alert.setContentText("No hay productos en el carrito. Seleccione al menos uno.");
            alert.showAndWait();
            return;
        }
        
        double total = 0;

        for(ItemCarrito item : carrito){
            Producto producto = item.getProducto();
            total += producto.getPrecio() * item.getCantidad();
            producto.setStock(producto.getStock() - item.getCantidad());
        }
        
        generarTicket(total);
        guardarProductos();
        carrito.clear();
        actualizarCarrito();
        actualizarTabla();
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("ENHORABUENA!");
        alert.setHeaderText(null);
        alert.setContentText("Compra realizada correctamente.");
        alert.showAndWait();      
    }
    
    
    public void actualizarTabla(){
    tvProductos.getItems().clear();
    tvProductos.getItems().addAll(listaProductos);
    }
    
    
    public void guardarProductos() {
    try {
        FileOutputStream fos = new FileOutputStream("productos.dat");
        ObjectOutputStream oos = new ObjectOutputStream(fos);
        oos.writeObject(listaProductos);
        oos.close();
        fos.close();
    } catch (IOException e) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("ERROR");
        alert.setHeaderText(null);
        alert.setContentText("Error al guardar los productos.Intente nuevamente.");
        alert.showAndWait();
    }
    }
      
    
    public void cargarProductos() {
    try {
        FileInputStream fis = new FileInputStream("productos.dat");
        ObjectInputStream ois = new ObjectInputStream(fis);
        listaProductos = (ArrayList<Producto>) ois.readObject();
        ois.close();
        fis.close();

    } catch (IOException | ClassNotFoundException e) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("ERROR");
        alerta.setHeaderText(null);
        alerta.setContentText("No se pudo leer el archivo de productos.");
        alerta.showAndWait();
    }
    }
    
    public void generarTicket(double total) {
    try {
        BufferedWriter bw = new BufferedWriter(new FileWriter("ticket.txt"));
        for (ItemCarrito item : carrito) {
            double subtotal = item.getProducto().getPrecio() * item.getCantidad();
            bw.write(item.getProducto().getNombre() + " - " + item.getCantidad() + " - $" + subtotal);
            bw.newLine();
        }
        bw.newLine();
        bw.write("TOTAL A PAGAR: $" + total);
        bw.close();
    } catch (IOException e) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("ERROR");
        alert.setHeaderText(null);
        alert.setContentText("No se pudo generar el ticket.");
        alert.showAndWait();
    }
    }
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        listaProductos = new ArrayList<>();
        carrito = new ArrayList<>();
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        
        cargarProductos();

        actualizarTabla();
        
    }    
    
}
