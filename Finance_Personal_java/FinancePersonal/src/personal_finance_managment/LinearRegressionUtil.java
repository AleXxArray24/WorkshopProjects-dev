package personal_finance_managment;

import Database.DatabaseManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilidad matemática para calcular la predicción de gastos usando Regresión Lineal Simple.
 * Editado por Alex
 */
public class LinearRegressionUtil { // se crea una clase para calcular la prediccion de gastos

    /**
     * Calcula una predicción rudimentaria del gasto total para el próximo mes.
     * Toma todos los meses de gastos históricos registrados para el usuario.
     *
     * @param userId El ID del usuario actual.
     * @return El monto estimado proyectado para el siguiente mes, o 0 si no hay datos suficientes.
     */
    public static double predictNextMonthExpense(int userId) { // se crea un METODO estatico para poder usarlo en cualquier parte del codigo
        List<Double> monthlyExpenses = new ArrayList<>();

        // Traer la sumatoria de gastos, de los más antiguos a los más recientes
        // Agrupamos por año y mes para mantener la secuencia histórica
        String query = "SELECT YEAR(expense_date) AS yr, MONTH(expense_date) AS mo, SUM(amount) AS total " +
                "FROM expense " +
                "WHERE user_id = ? " +
                "GROUP BY YEAR(expense_date), MONTH(expense_date) " +
                "ORDER BY yr ASC, mo ASC";

        try (PreparedStatement stmt = DatabaseManager.getConnection().prepareStatement(query)) {
            stmt.setInt(1, userId); 
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    monthlyExpenses.add(rs.getDouble("total"));
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al calcular predicción de regresión: " + ex.getMessage());
            return 0.0;
        }

        int n = monthlyExpenses.size();
        
        // Se necesitan al menos 2 meses de datos para trazar una línea y hacer una regresión
        if (n < 2) {
            return 0.0; // Información insuficiente para predecir
        }

        // x será el tiempo (1, 2, 3 ... n)
        // y será el gasto total del mes correspondiente
        // se crea la varialbe sumXY para calcular la pendiente y SumX2 para calcular la intersección
        double sumX = 0;
        double sumY = 0;
        double sumXY = 0;
        double sumX2 = 0;

        for (int i = 0; i < n; i++) {
            double x = i + 1; // Secuencia de tiempo iniciando en 1
            double y = monthlyExpenses.get(i);

            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumX2 += x * x;
        }

        // Fórmula de pendiente (m) y de intersección original (b)
        // y = mx + b
        double denominator = (n * sumX2) - (sumX * sumX);
        if (denominator == 0) {
            return monthlyExpenses.get(n - 1); // Evitamos división por cero en un caso completamente lineal neutro
        }

        double m = ((n * sumXY) - (sumX * sumY)) / denominator;
        double b = (sumY - (m * sumX)) / n;

        // Pronosticar para el mes siguiente (x = n + 1)
        double nextMonthX = n + 1;
        double predictedY = (m * nextMonthX) + b;

        // Evitar que la predicción dé cantidades negativas debido a la variación forzada
        return predictedY < 0 ? 0.0 : predictedY;
    }
}
