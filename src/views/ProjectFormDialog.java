package views;

import javax.swing.*;
import java.awt.*;
import service.JiraService;
import models.Utilisateur;

public class ProjectFormDialog extends JDialog {

    private MainFrame mainFrame;
    private JTextField nomField;

    public ProjectFormDialog(MainFrame frame) {
        // Fenêtre modale (bloquante), titre "Nouveau Projet"
        super(frame, "Nouveau Projet", true);
        this.mainFrame = frame;
        
        // Taille et position
        this.setSize(300, 150);
        this.setLocationRelativeTo(frame); // Centrer sur la fenêtre principale
        this.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 20));

        // Champ de saisie
        add(new JLabel("Nom du projet : "));
        nomField = new JTextField(15);
        add(nomField);

        // Bouton Créer
        JButton createBtn = new JButton("Créer");
        createBtn.addActionListener(e -> creerProjet());
        add(createBtn);
    }

    private void creerProjet() {
        String nom = nomField.getText().trim();
        
        if (nom.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le nom ne peut pas être vide !", "Erreur", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 1. Récupérer le service et l'utilisateur connecté
        JiraService service = mainFrame.getService();
        Utilisateur chef = service.getUtilisateurConnecte();

        // 2. Créer le projet via le service
        service.creerProjet(nom, chef);

        // 3. Confirmation et fermeture
        JOptionPane.showMessageDialog(this, "Projet '" + nom + "' créé avec succès !");
        dispose(); // Ferme la fenêtre
    }
}