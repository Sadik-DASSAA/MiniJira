import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import views.MainFrame;

public class Main {
    public static void main(String[] args) {
        // Optionnel : Mettre le look & feel du système (plus joli sous Windows)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Lancement de l'interface graphique
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
            System.out.println("🚀 Application Mini-Jira démarrée !");
        });
    }
}