package ud8.examen.hernandez;

import java.sql.Connection;
import java.sql.SQLException;

public class Principal {

    public static void main(String[] args) {
    	//Nos conectamos a la base de datos.
    	Connection con = Conexion.conectar();
    	
        // Comprobamos la conexión ANTES del try/catch
        if (con == null) {
            System.out.println("No se pudo establecer conexión con la BD.");
            return;
        }

        try {
        	
        	
        	con.setAutoCommit(false); //Quitamos el auto commit.

            // TRANSACCIÓN 1: insertar dos pagos
            PagoModel.insertPago(con,
                    new Pago(103, "PAGO3", "2026-05-25", 200.00));
            System.out.println("Insertado PAGO1");

            PagoModel.insertPago(con,
                    new Pago(103, "PAGO4", "2026-05-26", 350.00));
            System.out.println("Insertado PAGO2");
            
            
            con.commit();
            System.out.println("Transacción 1 completada\n");

            // TRANSACCIÓN 2: actualizar importes con IVA 21%
            double imp1 = PagoModel.getImporte(con, 103, "PAGO1");
            double imp2 = PagoModel.getImporte(con, 103, "PAGO2");

            double iva = 1.21;

            PagoModel.updateImporte(con, 103, "PAGO1", imp1 * iva);
            System.out.println("Actualizado PAGO1 con IVA");

            PagoModel.updateImporte(con, 103, "PAGO2", imp2 * iva);
            System.out.println("Actualizado PAGO2 con IVA");
            
            con.commit();
            System.out.println("Transacción 2 completada\n");

            // TRANSACCIÓN 3: borrar ambos pagos
            
            PagoModel.deletePago(con, 103, "PAGO1");
            System.out.println("PAGO1 con IVA eliminado");
            
            PagoModel.deletePago(con,  103, "PAGO2");
            System.out.println("PAGO2 con IVA eliminado");
            
            con.commit();
            System.out.println("Transacción 3 completada\n");

        } catch (SQLException e) {

            System.out.println("Error detectado, intentando rollback...");

            try {
            	
            		con.rollback();
                    System.out.println("Rollback realizado.");
                } catch (SQLException ex) {
                System.out.println("Error en rollback: " + ex.getMessage());
            }
   
            System.out.println("Error: " + e.getMessage());
        }
	}
}

