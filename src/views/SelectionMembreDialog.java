package views;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import models.Utilisateur;
import models.Projet;

public class SelectionMembreDialog extends JDialog {

    private JComboBox<Utilisateur> comboUsers;

    public SelectionMembreDialog(MainFrame frame) {
        super(frame, "Ajouter un membre", true);
        this.setSize(400, 200);
        this.setLocationRelativeTo(frame);
        this.setLayout(new BorderLayout());

        // 1. Récupérer le projet sélectionné dans le ManagerDashboard
        // On suppose que le ManagerDashboard est l'écran actif
        ManagerDashboard dashboard = (ManagerDashboard) frame.getContentPane(); 
        // Note: Si cela cause une erreur de cast, il faudra passer le projet en paramètre du constructeur.
        // Pour faire simple ici, on va demander de sélectionner le projet avant d'ouvrir la fenêtre, 
        // mais pour être sûr, passons par une méthode plus sûre.
    }
    
    // --- VERSION CORRIGÉE ET SÉCURISÉE ---
    // On change le constructeur pour accepter l'ID du projet directement
    public SelectionMembreDialog(MainFrame frame, String idProjet) {
        super(frame, "Recruter un membre", true);
        this.setSize(400, 200);
        this.setLocationRelativeTo(frame);
        this.setLayout(new BorderLayout());

        JLabel lbl = new JLabel("<html><b>Sélectionnez un développeur à inviter :</b></html>");
        lbl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        this.add(lbl, BorderLayout.NORTH);

        comboUsers = new JComboBox<>();
        
        // A. Récupérer TOUS les développeurs
        List<Utilisateur> tousLesDevs = frame.getService().getDeveloppeursSeulement();
        
        // B. Remplir la liste (FILTRE : On ne met pas ceux qui sont déjà membres)
        boolean personneDispo = false;
        for (Utilisateur u : tousLesDevs) {
            // Si l'utilisateur N'EST PAS encore membre de ce projet
            if (!frame.getService().estMembreDuProjet(idProjet, u.getId())) {
                comboUsers.addItem(u); // La méthode toString() qu'on a corrigée affichera le nom proprement
                personneDispo = true;
            }
        }

        if (!personneDispo) {
            comboUsers.addItem(null); // Juste pour éviter le vide
            lbl.setText("<html><font color='red'>Tous les développeurs sont déjà dans ce projet.</font></html>");
        }
        
        this.add(comboUsers, BorderLayout.CENTER);

        // BOUTON VALIDATION
        JPanel btnPanel = new JPanel();
        JButton btnValider = new JButton("Ajouter au projet");
        btnValider.setBackground(new Color(60, 179, 113)); // Vert
        btnValider.setForeground(Color.WHITE);
        
        btnValider.addActionListener(e -> {
            Utilisateur selected = (Utilisateur) comboUsers.getSelectedItem();
            if (selected != null) {
                frame.getService().ajouterMembreAuProjet(idProjet, selected.getId());
                JOptionPane.showMessageDialog(this, selected.getNom() + " a rejoint le projet !");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Aucun utilisateur sélectionné.");
            }
        });

        JButton btnAnnuler = new JButton("Annuler");
        btnAnnuler.addActionListener(e -> dispose());

        btnPanel.add(btnValider);
        btnPanel.add(btnAnnuler);
        this.add(btnPanel, BorderLayout.SOUTH);
    }
}