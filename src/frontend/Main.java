package frontend;

import backend.SchoolDatabase;
import javax.swing.SwingUtilities;
import javax.swing.JOptionPane; // Added for graceful error handling
import java.sql.SQLException; // Added to catch the exception

public class Main {
    public static void main(String[] args) {
        // We use invokeLater to ensure GUI initialization happens safely on the Event Dispatch Thread (EDT).
        SwingUtilities.invokeLater(() -> {
            try {
                // Instantiating the database here, which throws SQLException
                SchoolDatabase db = new SchoolDatabase(); 
                
                // If connection is successful, proceed with GUI
                new ConnexGUI(db);
            } catch (SQLException e) {
                // --- FATAL ERROR HANDLING ---
                // If the connection fails (e.g., wrong password, DB server offline), 
                // display a clear error message and exit the application.
                System.err.println("FATAL ERROR: Could not establish database connection or initialize system.");
                e.printStackTrace();
                
                JOptionPane.showMessageDialog(null, 
                    "Application failed to start: Database Connection Error.\n\n" +
                    "Please check your MySQL service status and connection credentials in SchoolDatabase.java.\n" +
                    "Details: " + e.getMessage(), 
                    "Database Error", 
                    JOptionPane.ERROR_MESSAGE);
                
                System.exit(1); // Exit with a non-zero status code
            }
        });
    }
}
