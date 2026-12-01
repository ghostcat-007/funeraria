package funeraria;

import java.awt.Graphics;
import java.awt.Image;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 *
 * @author papsi
 */
public class servicio extends javax.swing.JFrame {

    private static final String RUTA_FONDO = "/imagenes/Diapositiva1.PNG";

    public servicio() {
        this.setContentPane(new FondoPanel(RUTA_FONDO));
        initComponents();
        jPanel1.setOpaque(false);
        cargarOpcionesCombos();
        this.setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        this.setLocationRelativeTo(null);
    }

    private void cargarOpcionesCombos() {
        velatorio.setModel(new DefaultComboBoxModel<>(new String[]{
            "Capilla", "Domicilio", "Cremación", "Traslado"
        }));
        color.setModel(new DefaultComboBoxModel<>(new String[]{
            "Negro", "Blanco", "Café", "Gris", "Azul"
        }));
        tumba.setModel(new DefaultComboBoxModel<>(new String[]{
            "Madera", "Metálico", "Ecológico", "Urna"
        }));
    }

    private class FondoPanel extends JPanel {

        private final Image imagenFondo;

        public FondoPanel(String rutaRecurso) {
            URL url = getClass().getResource(rutaRecurso);
            if (url != null) {
                this.imagenFondo = new ImageIcon(url).getImage();
            } else {
                this.imagenFondo = null;
                System.err.println("No se encontró el fondo en el classpath: " + rutaRecurso);
            }
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (imagenFondo != null) {
                g.drawImage(imagenFondo, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

    private int registrarCliente() {
        String nombreCliente = nom_cliente.getText().trim();
        String telefono = tel.getText().trim();
        String direccion = dirreccion.getText().trim();

        if (nombreCliente.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Escribe el nombre del cliente antes de guardar.",
                "Dato faltante",
                JOptionPane.WARNING_MESSAGE
            );
            return -1;
        }

        String sqlCliente = "INSERT INTO clientes (nombre, telefono, direccion) VALUES (?, ?, ?)";
        Connection cn = conexion.getconexion();

        if (cn == null) {
            JOptionPane.showMessageDialog(
                this,
                "No se pudo conectar con la base de datos. Revisa XAMPP y el driver JDBC.",
                "Error de conexión",
                JOptionPane.ERROR_MESSAGE
            );
            return -1;
        }

        int idClienteGenerado = -1;

        try {
            try (PreparedStatement psCliente = cn.prepareStatement(sqlCliente, Statement.RETURN_GENERATED_KEYS)) {
                psCliente.setString(1, nombreCliente);
                psCliente.setString(2, telefono);
                psCliente.setString(3, direccion);
                psCliente.executeUpdate();

                try (ResultSet rs = psCliente.getGeneratedKeys()) {
                    if (rs.next()) {
                        idClienteGenerado = rs.getInt(1);
                    }
                }
            }

            if (idClienteGenerado > 0) {
                id_cliente.setText(String.valueOf(idClienteGenerado));
                JOptionPane.showMessageDialog(
                    this,
                    "Cliente registrado con el ID: " + idClienteGenerado,
                    "Cliente guardado",
                    JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "No se obtuvo el ID del cliente registrado.",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Error al guardar el cliente: " + e.getMessage(),
                "Error SQL",
                JOptionPane.ERROR_MESSAGE
            );
            e.printStackTrace();
        } finally {
            try {
                cn.close();
            } catch (SQLException closeEx) {
                closeEx.printStackTrace();
            }
        }

        return idClienteGenerado;
    }

private void registrarDifunto() {
        String nombreDifunto = difundo.getText().trim();
        String causaMuerte = causa.getText().trim();
        String textoIdCliente = id_cliente.getText().trim();

        if (nombreDifunto.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Escribe el nombre del difunto antes de guardar.",
                "Dato faltante",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (textoIdCliente.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Primero registra o escribe el ID del cliente.",
                "Falta ID de cliente",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int idClienteRef;
        try {
            idClienteRef = Integer.parseInt(textoIdCliente);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "El ID del cliente debe ser un número.",
                "ID inválido",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        java.util.Date fechaNacUtil = nacimiento.getDate() != null ? nacimiento.getDate() : new java.util.Date();
        java.util.Date fechaFallUtil = fallecimiento.getDate() != null ? fallecimiento.getDate() : new java.util.Date();
        java.sql.Date fechaNacimiento = new java.sql.Date(fechaNacUtil.getTime());
        java.sql.Date fechaFallecimiento = new java.sql.Date(fechaFallUtil.getTime());

        // Ajusta "id_cliente" si en tu tabla difuntos se llama distinto (por ejemplo "cliente_id")
        String sqlDifunto = "INSERT INTO difuntos (id_cliente, nombre_completo, fecha_nacimiento, fecha_fallecimiento, causa_deceso) VALUES (?, ?, ?, ?, ?)";

        Connection cn = conexion.getconexion();
        if (cn == null) {
            JOptionPane.showMessageDialog(
                this,
                "No se pudo conectar con la base de datos.",
                "Error de conexión",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try (PreparedStatement psDifunto = cn.prepareStatement(sqlDifunto)) {
            psDifunto.setInt(1, idClienteRef);
            psDifunto.setString(2, nombreDifunto);
            psDifunto.setDate(3, fechaNacimiento);
            psDifunto.setDate(4, fechaFallecimiento);
            psDifunto.setString(5, causaMuerte);
            psDifunto.executeUpdate();

            JOptionPane.showMessageDialog(
                this,
                "Difunto registrado correctamente.",
                "Difunto guardado",
                JOptionPane.INFORMATION_MESSAGE
            );
            limpiarDifunto();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Error al guardar el difunto: " + e.getMessage(),
                "Error SQL",
                JOptionPane.ERROR_MESSAGE
            );
            e.printStackTrace();
        } finally {
            try {
                cn.close();
            } catch (SQLException closeEx) {
                closeEx.printStackTrace();
            }
        }
    } 

    private void limpiarDifunto() {
        id_cliente.setText("");
        difundo.setText("");
        causa.setText("");
    }

    private void limpiarFormulario() {
        id_cliente.setText("");
        nom_cliente.setText("");
        tel.setText("");
        dirreccion.setText("");
        correo.setText("");
        difundo.setText("");
        causa.setText("");
        if (velatorio.getItemCount() > 0) {
            velatorio.setSelectedIndex(0);
        }
        if (color.getItemCount() > 0) {
            color.setSelectedIndex(0);
        }
        if (tumba.getItemCount() > 0) {
            tumba.setSelectedIndex(0);
        }
    }
    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel6 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        nom_cliente = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        tel = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        dirreccion = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        correo = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        difundo = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        nacimiento = new com.toedter.calendar.JCalendar();
        fallecimiento = new com.toedter.calendar.JCalendar();
        jScrollPane1 = new javax.swing.JScrollPane();
        causa = new javax.swing.JTextArea();
        velatorio = new javax.swing.JComboBox<>();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        color = new javax.swing.JComboBox<>();
        jLabel14 = new javax.swing.JLabel();
        tumba = new javax.swing.JComboBox<>();
        registrar = new javax.swing.JButton();
        cancelar = new javax.swing.JButton();
        regresp = new javax.swing.JButton();
        jLabel15 = new javax.swing.JLabel();
        id_cliente = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        id_difundo = new javax.swing.JTextField();

        jLabel6.setText("jLabel6");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 2, 36)); // NOI18N
        jLabel1.setText("servicio funeraria");

        jLabel2.setText("nombre del cliente ");

        nom_cliente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                nom_clienteActionPerformed(evt);
            }
        });

        jLabel4.setText("telefono");

        tel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                telActionPerformed(evt);
            }
        });

        jLabel5.setText("direccion");

        dirreccion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                dirreccionActionPerformed(evt);
            }
        });

        jLabel7.setText("correio electronico: ");

        correo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                correoActionPerformed(evt);
            }
        });

        jLabel8.setText("nombre del difundo");

        difundo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                difundoActionPerformed(evt);
            }
        });

        jLabel9.setText("fecha de nacimiento");

        jLabel10.setText("fecha de fallecimiento");

        jLabel11.setText("causa de muerte");

        causa.setColumns(20);
        causa.setRows(5);
        jScrollPane1.setViewportView(causa);

        velatorio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                velatorioActionPerformed(evt);
            }
        });

        jLabel12.setText("tipo de velatoria");

        jLabel13.setText("color de tumba");

        color.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { " " }));
        color.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                colorActionPerformed(evt);
            }
        });

        jLabel14.setText("tipo de tumba");

        tumba.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { " " }));
        tumba.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tumbaActionPerformed(evt);
            }
        });

        registrar.setText("registrarlo");
        registrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                registrarActionPerformed(evt);
            }
        });

        cancelar.setText("cancelar orden");
        cancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cancelarActionPerformed(evt);
            }
        });

        regresp.setText("regresar al menu");
        regresp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                regrespActionPerformed(evt);
            }
        });

        jLabel15.setText("id del cliente");

        jLabel16.setText("id del difundo");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(348, 348, 348)
                        .addComponent(jLabel1))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jLabel15)
                        .addGap(194, 194, 194)
                        .addComponent(jLabel16)
                        .addGap(261, 261, 261)
                        .addComponent(jLabel12))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(id_cliente, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(194, 194, 194)
                        .addComponent(id_difundo, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(237, 237, 237)
                        .addComponent(velatorio, javax.swing.GroupLayout.PREFERRED_SIZE, 259, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jLabel3)
                        .addGap(6, 6, 6)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(nom_cliente, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(43, 43, 43)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel8)
                            .addComponent(difundo, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel9))
                        .addGap(123, 123, 123)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(color, javax.swing.GroupLayout.PREFERRED_SIZE, 259, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel4)
                            .addComponent(tel, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5)
                            .addComponent(dirreccion, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7)
                            .addComponent(correo, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(43, 43, 43)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(nacimiento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel10))
                        .addGap(144, 144, 144)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel14)
                            .addComponent(tumba, javax.swing.GroupLayout.PREFERRED_SIZE, 259, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(registrar)
                                .addGap(68, 68, 68)
                                .addComponent(cancelar))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(regresp)
                        .addGap(137, 137, 137)
                        .addComponent(fallecimiento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(267, 267, 267)
                        .addComponent(jLabel11))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(267, 267, 267)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(236, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(jLabel1)
                .addGap(36, 36, 36)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel15)
                    .addComponent(jLabel16)
                    .addComponent(jLabel12))
                .addGap(4, 4, 4)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(id_difundo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(2, 2, 2)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(id_cliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(velatorio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(6, 6, 6)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(70, 70, 70)
                        .addComponent(jLabel3))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(jLabel2)
                        .addGap(6, 6, 6)
                        .addComponent(nom_cliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel8)
                        .addGap(6, 6, 6)
                        .addComponent(difundo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(6, 6, 6)
                        .addComponent(jLabel9))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(jLabel13)
                        .addGap(12, 12, 12)
                        .addComponent(color, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(1, 1, 1)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(2, 2, 2)
                        .addComponent(jLabel4)
                        .addGap(6, 6, 6)
                        .addComponent(tel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(jLabel5)
                        .addGap(6, 6, 6)
                        .addComponent(dirreccion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel7)
                        .addGap(6, 6, 6)
                        .addComponent(correo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(nacimiento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(jLabel10))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addComponent(jLabel14)
                        .addGap(18, 18, 18)
                        .addComponent(tumba, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(47, 47, 47)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(registrar)
                            .addComponent(cancelar))))
                .addGap(12, 12, 12)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(30, 30, 30)
                        .addComponent(regresp))
                    .addComponent(fallecimiento, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6)
                .addComponent(jLabel11)
                .addGap(6, 6, 6)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(56, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void velatorioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_velatorioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_velatorioActionPerformed

    private void regrespActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_regrespActionPerformed
  menu nuevaVentana = new menu();
        nuevaVentana.setVisible(true);
        nuevaVentana.setLocationRelativeTo(null);
        this.dispose();         // TODO add your handling code here:
    }//GEN-LAST:event_regrespActionPerformed

    private void registrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_registrarActionPerformed
int idGuardado = registrarCliente();
    if (idGuardado > 0) {
        registrarDifunto();
    }
    }//GEN-LAST:event_registrarActionPerformed

    private void cancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelarActionPerformed
limpiarFormulario();    }//GEN-LAST:event_cancelarActionPerformed

    private void nom_clienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_nom_clienteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_nom_clienteActionPerformed

    private void telActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_telActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_telActionPerformed

    private void dirreccionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_dirreccionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_dirreccionActionPerformed

    private void correoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_correoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_correoActionPerformed

    private void difundoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_difundoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_difundoActionPerformed

    private void colorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_colorActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_colorActionPerformed

    private void tumbaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tumbaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tumbaActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(servicio.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(servicio.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(servicio.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(servicio.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new servicio().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton cancelar;
    private javax.swing.JTextArea causa;
    private javax.swing.JComboBox<String> color;
    private javax.swing.JTextField correo;
    private javax.swing.JTextField difundo;
    private javax.swing.JTextField dirreccion;
    private com.toedter.calendar.JCalendar fallecimiento;
    private javax.swing.JTextField id_cliente;
    private javax.swing.JTextField id_difundo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private com.toedter.calendar.JCalendar nacimiento;
    private javax.swing.JTextField nom_cliente;
    private javax.swing.JButton registrar;
    private javax.swing.JButton regresp;
    private javax.swing.JTextField tel;
    private javax.swing.JComboBox<String> tumba;
    private javax.swing.JComboBox<String> velatorio;
    // End of variables declaration//GEN-END:variables
}
