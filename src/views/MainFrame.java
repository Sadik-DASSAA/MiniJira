package views;

import javax.swing.*;
import java.awt.*;
import service.JiraService;
import models.Utilisateur;
import models.Developpeur;

public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JiraService service;

    public MainFrame() {
        this.service = new JiraService();
        this.setTitle("Mini-Jira ERP");
        this.setSize(1200, 800);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Ecran de Login par défaut
        mainPanel.add(new LoginPanel(this), "LOGIN");
        this.add(mainPanel);
        cardLayout.show(mainPanel, "LOGIN");
    }

    // C'EST ICI QUE SE FAIT LA SÉPARATION DES 3 VUES
    public void afficherEcran(String nomEcran) {
        if (nomEcran.equals("DASHBOARD")) {
            // 1. On nettoie tout pour éviter les conflits
            mainPanel.removeAll();
            mainPanel.add(new LoginPanel(this), "LOGIN"); 

            // 2. On récupère l'utilisateur connecté
            Utilisateur moi = service.getUtilisateurConnecte();
            String role = "";
            if (moi instanceof Developpeur) role = ((Developpeur) moi).getSpecialite();

            // 3. ON CHOISIT LE BON FICHIER DASHBOARD SELON LE RÔLE
            if ("Manager".equalsIgnoreCase(role)) {
                // Si c'est le Super Admin -> Vue AdminDashboard (Bleu foncé)
                mainPanel.add(new AdminDashboard(this), "DASHBOARD");
                System.out.println("Chargement Vue ADMIN");
            } 
            else if ("Chef".equalsIgnoreCase(role) || "Chef de Projet".equalsIgnoreCase(role)) {
                // Si c'est un Chef -> Vue ManagerDashboard (Gris clair)
                mainPanel.add(new ManagerDashboard(this), "DASHBOARD");
                System.out.println("Chargement Vue MANAGER");
            } 
            else {
                // Sinon (Dev) -> Vue DeveloperDashboard (Blanc épuré)
                mainPanel.add(new DeveloperDashboard(this), "DASHBOARD");
                System.out.println("Chargement Vue DEV");
            }
        }
        
        cardLayout.show(mainPanel, nomEcran);
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    public JiraService getService() { return service; }


    private void initDonneesTest() {
        try {
            models.Utilisateur admin = new models.Developpeur("Admin", "Super", "admin@jira.com", "Chef");
            service.inscrireUtilisateur(admin);
            
            // Un projet et des tickets pour que le tableau ne soit pas vide
            models.Projet p = service.creerProjet("Projet Test", admin);
            service.creerBug(p.getId(), "Bug Test 1", "Description", com.jira.enums.Priorite.HAUTE, "v1", com.jira.enums.TypeBug.BACKEND);
            
            System.out.println("Données chargées.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}