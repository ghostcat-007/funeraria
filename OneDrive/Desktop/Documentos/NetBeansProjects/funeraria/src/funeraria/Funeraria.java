package funeraria;

import java.sql.Connection;

/**
 *
 * @author papsi
 */
public class Funeraria {

    public static void main(String[] args) {
        // Asegúrate de que este nombre coincida exactamente con el método en tu clase conexion
        Connection cn = conexion.getconexion();

        if (cn != null) {
            System.out.println("¡Conexión exitosa!");
            try {
                cn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("Fallo al conectar. Revisa XAMPP y el Driver JDBC.");
        }
    }
}