/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views_secundary;

import Database.DatabaseManager;
import Database.UserSession;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import personal_finance_managment.LinearRegressionUtil;
import java.awt.Color;
import java.awt.Font;
import javax.swing.JLabel;

/**
 *
 * @author alexi
 */
public class INICIO extends javax.swing.JPanel {

    /**
     * Creates new form INICIO
     */
    public INICIO() {
        initComponents();
        updateComponents();
    }
    
    private void updateComponents() {
        tabla_inicio();
        transacciones();
        actualizacion_barra_progreso();
        prediccion_gastos();
        aplicarEstilosPremium();
    }
    
    private void tabla_inicio() {
        try {
            // Prepare the SQL statements to retrieve data for the current user
            String balanceQuery = "SELECT COALESCE(SUM(balance), 0) AS total_balance FROM account WHERE user_id = ?";
            String liabilitiesQuery = "SELECT COALESCE(SUM(liabilities), 0) AS total_liabilities FROM account WHERE user_id = ?";
            String incomeQuery = "SELECT COALESCE(SUM(amount), 0) AS total_income FROM income WHERE user_id = ? AND MONTH(income_date) = MONTH(NOW()) AND YEAR(income_date) = YEAR(NOW())";
            String expenseQuery = "SELECT COALESCE(SUM(amount), 0) AS total_expense FROM expense WHERE user_id = ? AND MONTH(expense_date) = MONTH(NOW()) AND YEAR(expense_date) = YEAR(NOW())";

            // Ejecutar las consultas para el saldo, los ingresos y los gastos
            PreparedStatement balanceStmt = DatabaseManager.getConnection().prepareStatement(balanceQuery);
            balanceStmt.setInt(1, UserSession.userId);
            ResultSet balanceRs = balanceStmt.executeQuery();

            PreparedStatement liabilitiesStmt = DatabaseManager.getConnection().prepareStatement(liabilitiesQuery);
            liabilitiesStmt.setInt(1, UserSession.userId);
            ResultSet liabilitiesRs = liabilitiesStmt.executeQuery();

            PreparedStatement incomeStmt = DatabaseManager.getConnection().prepareStatement(incomeQuery);
            incomeStmt.setInt(1, UserSession.userId);
            ResultSet incomeRs = incomeStmt.executeQuery();

            PreparedStatement expenseStmt = DatabaseManager.getConnection().prepareStatement(expenseQuery);
            expenseStmt.setInt(1, UserSession.userId);
            ResultSet expenseRs = expenseStmt.executeQuery();

            // Obtener los valores de los resultados
            int totalBalance = (int) (balanceRs.next() ? balanceRs.getDouble("total_balance") : 0);
            int totalLiabilities = (int) (liabilitiesRs.next() ? liabilitiesRs.getDouble("total_liabilities") : 0);
            int totalIncome = (int) (incomeRs.next() ? incomeRs.getDouble("total_income") : 0);
            int totalExpense = (int) (expenseRs.next() ? expenseRs.getDouble("total_expense") : 0);

            // Usar los componentes de la interfaz de usuario de la pagina de inicio
            balanceLabel3.setText(String.valueOf(totalBalance));
            liabilitiesLabel.setText(String.valueOf(totalLiabilities));
            incomeLabel.setText(String.valueOf(totalIncome));
            expenseLabel.setText(String.valueOf(totalExpense));

            // Cerrar el conjunto de resultados y declaraciones
            balanceRs.close();
            balanceStmt.close();
            liabilitiesRs.close();
            liabilitiesStmt.close();
            incomeRs.close();
            incomeStmt.close();
            expenseRs.close();
            expenseStmt.close();
        } catch (SQLException ex) {
            // Handle any SQL errors
            ex.printStackTrace();
        }
    }
     
    
    private void transacciones() {
        DefaultTableModel model = (DefaultTableModel) transactionTable.getModel();
        model.setRowCount(0); 

        try {
            String query = "SELECT t.transaction_id, t.type, t.amount, t.statement, t.time, a.account_type " +
                    "FROM transaction t " +
                    "INNER JOIN account a ON t.account_id = a.account_id " +
                    "WHERE a.user_id = ? order by t.time desc";
            PreparedStatement pstmt = DatabaseManager.getConnection().prepareStatement(query);
            pstmt.setInt(1, UserSession.userId); // Assuming userId is accessible from UserSession

            ResultSet rs = pstmt.executeQuery();

            // Iterar sobre el conjunto de resultados y agregar datos al modelo de la tabla
            while (rs.next()) {
                int transactionId = rs.getInt("transaction_id");
                String type = rs.getString("type");
                double amount = rs.getDouble("amount");
                String statement = rs.getString("statement");
                String time = rs.getString("time");
                String accountName = rs.getString("account_type");

                // agregar una fila al modelo de la tabla
                model.addRow(new Object[] { transactionId, accountName, type, amount, statement, time });
            }

            rs.close();
            pstmt.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null,
                    "Se produjo un error al poblar la tabla de transacciones  " + ex.getMessage());
        }
    }
    
   
    
    public void actualizacion_barra_progreso() {
        try {
            // Get total income for this month
            String incomeQuery = "SELECT COALESCE(SUM(amount), 0) AS total_income " +
                    "FROM income " +
                    "WHERE user_id = ? " +
                    "AND MONTH(income_date) = MONTH(CURRENT_DATE()) " +
                    "AND YEAR(income_date) = YEAR(CURRENT_DATE())";
            PreparedStatement incomeStmt = DatabaseManager.getConnection().prepareStatement(incomeQuery);
            incomeStmt.setInt(1, UserSession.userId);
            ResultSet incomeResult = incomeStmt.executeQuery();

            double totalIncome = 0;
            if (incomeResult.next()) {
                totalIncome = incomeResult.getDouble("total_income");
            }

            // OBTENER LOS GASTOS TOTALES PARA ESTE MES
            String expenseQuery = "SELECT COALESCE(SUM(amount), 0) AS total_expense " +
                    "FROM expense " +
                    "WHERE user_id = ? " +
                    "AND MONTH(expense_date) = MONTH(CURRENT_DATE()) " +
                    "AND YEAR(expense_date) = YEAR(CURRENT_DATE())";
            PreparedStatement expenseStmt = DatabaseManager.getConnection().prepareStatement(expenseQuery);
            expenseStmt.setInt(1, UserSession.userId);
            ResultSet expenseResult = expenseStmt.executeQuery();

            int totalExpense = 0;
            if (expenseResult.next()) {
                totalExpense = (int) expenseResult.getDouble("total_expense");
            }

            // CALCULAR EL DINERO AHORRADO
            int savedMoney = (int) (totalIncome - totalExpense);

            // Obtener el monto objetivo de este mes
            String targetAmountQuery = "SELECT amount FROM target_amount " +
                    "WHERE user_id = ?";
            PreparedStatement targetAmountStmt = DatabaseManager.getConnection().prepareStatement(targetAmountQuery);
            targetAmountStmt.setInt(1, UserSession.userId);
            ResultSet targetAmountResult = targetAmountStmt.executeQuery();

            double targetAmount = 0;
            if (targetAmountResult.next()) {
                targetAmount = targetAmountResult.getDouble("amount");
            }

            // Calcular el porcentaje alcanzado hacia la cantidad objetivo
            double percentage = 0;
            if (targetAmount != 0) {
                percentage = (savedMoney / targetAmount) * 100;
            }

            // Actualizar la barra de progreso 
            int progress = (int) Math.round(percentage);
            jProgressBar1.setValue(progress);
            progressLabel.setText(savedMoney + "/" + targetAmount);

            // Cerrrar conjuntos de resultados y declaraciones
            incomeResult.close();
            incomeStmt.close();
            expenseResult.close();
            expenseStmt.close();
            targetAmountResult.close();
            targetAmountStmt.close();
        } catch (SQLException ex) {
            ex.printStackTrace(); // Handle SQL exception
        }
    }
    
    private void prediccion_gastos() {
        // Calcular predicción
        double nextMonthPrediction = LinearRegressionUtil.predictNextMonthExpense(UserSession.userId);
        
        // Crear el Label dinámicamente
        JLabel predictionLabel = new JLabel(String.format("Predicción siguiente mes: $%.2f", nextMonthPrediction));
        predictionLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        predictionLabel.setForeground(new Color(204, 0, 0)); // Rojo oscuro para resaltar el gasto proyectado
        predictionLabel.setBounds(30, 170, 210, 25);
        
        // Añadir el label al panel de gastos (jPanel12)
        jPanel12.add(predictionLabel);
        jPanel12.revalidate();
        jPanel12.repaint();
    }
    
    private void aplicarEstilosPremium() {
        // Fondo general gris muy claro estilo dashboard web
        Home_tab3.setBackground(new java.awt.Color(245, 245, 247)); 

        // Arreglo de los paneles que representan "Tarjetas" de resumen
        javax.swing.JPanel[] tarjetas = {jPanel10, jPanel6, jPanel11, jPanel12, jPanel2};
        
        for (javax.swing.JPanel panel : tarjetas) {
            panel.setBackground(java.awt.Color.WHITE); // Fondo blanco puro para contraste
            panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(5, 5, 5, 5)); // Eliminar el borde rígido que trae por defecto
        }
        
        // Estilizar barra de progreso para que parezca moderna
        jProgressBar1.setBorderPainted(false);
        jProgressBar1.setBackground(new java.awt.Color(230, 230, 230)); // Gris de carril
        jProgressBar1.setForeground(new java.awt.Color(0, 153, 102)); // Verde esmeralda de progreso

        // Estilizar tabla para que no parezca una cuadrícula vieja de Excel
        transactionTable.setRowHeight(35);
        transactionTable.setIntercellSpacing(new java.awt.Dimension(0, 0));
        transactionTable.setShowVerticalLines(false);
        transactionTable.setShowHorizontalLines(true);
        transactionTable.setSelectionBackground(new java.awt.Color(232, 240, 254)); // Azul muy tenue al seleccionar
        transactionTable.setSelectionForeground(java.awt.Color.BLACK);
        transactionTable.getTableHeader().setBackground(java.awt.Color.WHITE);
        transactionTable.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        
        // Quitar borde al panel de envoltura de la tabla (ScrollPane)
        jScrollPane3.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        jScrollPane3.getViewport().setBackground(java.awt.Color.WHITE);
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        Home_tab3 = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        balanceLabel3 = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        liabilitiesLabel = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        incomeLabel = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jPanel12 = new javax.swing.JPanel();
        expenseLabel = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel31 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        transactionTable = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        jLabel41 = new javax.swing.JLabel();
        jProgressBar1 = new javax.swing.JProgressBar();
        progressLabel = new javax.swing.JLabel();

        Home_tab3.setBackground(new java.awt.Color(255, 255, 255));
        Home_tab3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel10.setBackground(new java.awt.Color(204, 204, 204));
        jPanel10.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel10.setLayout(null);

        balanceLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        balanceLabel3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                balanceLabel3ActionPerformed(evt);
            }
        });
        jPanel10.add(balanceLabel3);
        balanceLabel3.setBounds(70, 190, 130, 30);

        jLabel9.setFont(new java.awt.Font("Comic Sans MS", 1, 18)); // NOI18N
        jLabel9.setText("SALDO ACTUAL");
        jPanel10.add(jLabel9);
        jLabel9.setBounds(60, 150, 180, 40);

        jLabel20.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/saldo_actual.png"))); // NOI18N
        jPanel10.add(jLabel20);
        jLabel20.setBounds(70, 10, 150, 130);

        Home_tab3.add(jPanel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 40, 250, 230));

        jPanel6.setBackground(new java.awt.Color(204, 204, 204));
        jPanel6.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        liabilitiesLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        liabilitiesLabel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                liabilitiesLabelActionPerformed(evt);
            }
        });
        jPanel6.add(liabilitiesLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 190, 140, 30));

        jLabel10.setFont(new java.awt.Font("Comic Sans MS", 1, 18)); // NOI18N
        jLabel10.setText("RESPONSABILIDAD");
        jPanel6.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 160, -1, -1));

        jLabel16.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/responsabilidad_financiera (1).png"))); // NOI18N
        jPanel6.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 10, 150, 130));

        Home_tab3.add(jPanel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 40, 240, 230));

        jPanel11.setBackground(new java.awt.Color(204, 204, 204));
        jPanel11.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel11.setLayout(null);

        incomeLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jPanel11.add(incomeLabel);
        incomeLabel.setBounds(60, 190, 130, 30);

        jLabel11.setFont(new java.awt.Font("Comic Sans MS", 1, 18)); // NOI18N
        jLabel11.setText("INGRESOS DEL MES ");
        jPanel11.add(jLabel11);
        jLabel11.setBounds(30, 150, 210, 40);

        jLabel14.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/ingresos_del_mes.png"))); // NOI18N
        jPanel11.add(jLabel14);
        jLabel14.setBounds(60, 10, 150, 140);

        Home_tab3.add(jPanel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 40, 250, 230));

        jPanel12.setBackground(new java.awt.Color(204, 204, 204));
        jPanel12.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel12.setLayout(null);

        expenseLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jPanel12.add(expenseLabel);
        expenseLabel.setBounds(60, 190, 130, 30);

        jLabel12.setFont(new java.awt.Font("Comic Sans MS", 1, 18)); // NOI18N
        jLabel12.setText("GASTOS DEL MES ");
        jPanel12.add(jLabel12);
        jLabel12.setBounds(40, 140, 173, 40);

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Icon/gastos_del_mes.png"))); // NOI18N
        jPanel12.add(jLabel4);
        jLabel4.setBounds(60, 0, 150, 150);

        Home_tab3.add(jPanel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(1020, 40, 240, 230));

        jLabel31.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel31.setText("Transacciones");
        Home_tab3.add(jLabel31, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 270, 110, 30));

        transactionTable.setBackground(new java.awt.Color(204, 204, 204));
        transactionTable.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        transactionTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Transación Id", "Cuenta Id", "Tipo de Transacción", "Monto", "Nota", "Fecha"
            }
        ));
        jScrollPane3.setViewportView(transactionTable);

        Home_tab3.add(jScrollPane3, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 300, 1300, 330));

        jPanel2.setBackground(new java.awt.Color(214, 214, 214));
        jPanel2.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel41.setFont(new java.awt.Font("Lucida Bright", 0, 18)); // NOI18N
        jLabel41.setText("Ahorro mensual:");
        jPanel2.add(jLabel41, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, -1, 20));

        jProgressBar1.setBackground(new java.awt.Color(255, 255, 255));
        jProgressBar1.setForeground(new java.awt.Color(0, 0, 0));
        jPanel2.add(jProgressBar1, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 20, 190, 20));

        progressLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        progressLabel.setText("No Data Available");
        jPanel2.add(progressLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 20, 130, -1));

        Home_tab3.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 660, 500, 60));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1524, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(Home_tab3, javax.swing.GroupLayout.PREFERRED_SIZE, 1524, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 779, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(Home_tab3, javax.swing.GroupLayout.PREFERRED_SIZE, 779, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void balanceLabel3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_balanceLabel3ActionPerformed
        // PASS
    }//GEN-LAST:event_balanceLabel3ActionPerformed

    private void liabilitiesLabelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_liabilitiesLabelActionPerformed
        // PASS
    }//GEN-LAST:event_liabilitiesLabelActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel Home_tab3;
    private javax.swing.JTextField balanceLabel3;
    private javax.swing.JTextField expenseLabel;
    private javax.swing.JTextField incomeLabel;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JProgressBar jProgressBar1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTextField liabilitiesLabel;
    private javax.swing.JLabel progressLabel;
    private javax.swing.JTable transactionTable;
    // End of variables declaration//GEN-END:variables
}
