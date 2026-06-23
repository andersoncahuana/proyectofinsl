package pe.edu.upeu.proyectoVentas;

import pe.edu.upeu.proyectoVentas.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.ResultSet;

public class CheckDb {
    public static void main(String[] args) {
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM usuario");
            System.out.println("Usuarios:");
            boolean hasRows = false;
            while(rs.next()) {
                hasRows = true;
                System.out.println(rs.getString("nombre") + " - " + rs.getString("credenciales"));
            }
            if(!hasRows) System.out.println("0 usuarios.");
        } catch(Exception e) {
            e.printStackTrace();
        }
        System.exit(0);
    }
}
