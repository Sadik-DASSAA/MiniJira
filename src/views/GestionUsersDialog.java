package views;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import service.JiraService;
import models.Utilisateur;
import models.Developpeur;

public class GestionUsersDialog extends JDialog {

    private MainFrame mainFrame;
    private JTable usersTable;
    private DefaultTableModel tableModel;

    public GestionUsersDialog(MainFrame frame) {
        super(frame, "Administration (Super Admin)", true);
        this.mainFrame = frame;

        // =========================================================================
        // 0. SÉCURITÉ : VÉRIFICATION DU RÔLE MANAGER
        // =========================================================================
        Utilisateur moi = frame.getService().getUtilisateurConnecte();
        boolean isManager = false;

        if (moi instanceof Developpeur) {
            String spec = ((Developpeur) moi).getSpecialite();
            if ("Manager".equalsIgnoreCase(spec)) {
                isManager = true;
            }
        }

        if (!isManager) {
            JOptionPane.showMessageDialog(frame, "⛔ ACCÈS REFUSÉ\nSeul l'Administrateur peut gérer les utilisateurs.", "Sécurité", JOptionPane.ERROR_MESSAGE);
            SwingUtilities.invokeLater(this::dispose);
            return;
        }

        this.setSize(900, 500); // Un peu plus large pour la colonne Statut
        this.setLocationRelativeTo(frame);
        this.setLayout(new BorderLayout());

        // =========================================================================
        // 1. LE TABLEAU DES UTILISATEURS
        // =========================================================================
        // AJOUT DE LA COLONNE "STATUT"
        String[] columns = {"ID", "Nom Complet", "Email", "Rôle", "Statut"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        usersTable = new JTable(tableModel);
        usersTable.setRowHeight(25);
        usersTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        usersTable.getTableHeader().setBackground(Color.LIGHT_GRAY);
        
        chargerUtilisateurs();

        this.add(new JScrollPane(usersTable), BorderLayout.CENTER);

        // =========================================================================
        // 2. LES BOUTONS D'ACTION
        // =========================================================================
        JPanel btnPanel = new JPanel();

        // A. CRÉER
        JButton createBtn = new JButton("➕ Créer");
        createBtn.setBackground(new Color(46, 139, 87));
        createBtn.setForeground(Color.WHITE);
        createBtn.addActionListener(e -> creerUtilisateurAction());
        btnPanel.add(createBtn);

        // B. CHANGER RÔLE
        JButton roleBtn = new JButton("👑 Rôle");
        roleBtn.setBackground(Color.ORANGE);
        roleBtn.addActionListener(e -> changerRoleAction());
        btnPanel.add(roleBtn);
        
        // C. ACTIVER / DÉSACTIVER (NOUVEAU)
        JButton statusBtn = new JButton("⚡ Activer/Désactiver");
        statusBtn.setBackground(Color.DARK_GRAY);
        statusBtn.setForeground(Color.WHITE);
        statusBtn.addActionListener(e -> changerStatutAction());
        btnPanel.add(statusBtn);

        // D. SUPPRIMER
        JButton deleteBtn = new JButton("🗑️ Supprimer");
        deleteBtn.setBackground(Color.RED);
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.addActionListener(e -> supprimerAction());
        btnPanel.add(deleteBtn);

        // E. FERMER
        JButton closeBtn = new JButton("Fermer");
        closeBtn.addActionListener(e -> dispose());
        btnPanel.add(closeBtn);

        this.add(btnPanel, BorderLayout.SOUTH);
    }


    private void chargerUtilisateurs() {
        tableModel.setRowCount(0);
        JiraService service = mainFrame.getService();
        List<Utilisateur> users = service.getUtilisateurs();
        
        for (Utilisateur u : users) {
            String role = "Inconnu";
            if (u instanceof Developpeur) role = ((Developpeur) u).getSpecialite();
            
            // --- CORRECTION ICI ---
            // On regarde la vraie valeur dans l'objet
            String statut;
            if (u.isActif()) {
                statut = "🟢 Actif";
            } else {
                statut = "🔴 Désactivé"; // Affichage clair pour l'admin
            }
            // ----------------------
            
            Object[] row = { u.getId(), u.getNomComplet(), u.getEmail(), role, statut };
            tableModel.addRow(row);
        }
    }

    // --- ACTION : CRÉER ---
    private void creerUtilisateurAction() {
        JTextField nomField = new JTextField();
        JTextField prenomField = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passField = new JPasswordField();
        String[] roles = {"Developpeur", "Chef", "Manager"};
        JComboBox<String> roleCombo = new JComboBox<>(roles);

        Object[] message = {
            "Nom :", nomField, "Prénom :", prenomField,
            "Email :", emailField, "Mot de passe :", passField,
            "Rôle :", roleCombo
        };

        if (JOptionPane.showConfirmDialog(this, message, "Nouveau", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            String email = emailField.getText().trim();
            String pass = new String(passField.getPassword());
            if (email.isEmpty() || pass.isEmpty()) return;

            Developpeur nouveau = new Developpeur(nomField.getText(), prenomField.getText(), email, (String) roleCombo.getSelectedItem());
            nouveau.setMotDePasse(pass);

            mainFrame.getService().inscrireUtilisateur(nouveau);
            
            // LOG AUDIT
            mainFrame.getService().logAction("Création User", "Création du compte : " + email);
            
            chargerUtilisateurs();
            JOptionPane.showMessageDialog(this, "Utilisateur créé !");
        }
    }

    // --- ACTION : CHANGER RÔLE ---
    private void changerRoleAction() {
        int row = usersTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Sélectionnez un utilisateur."); return; }

        String id = (String) tableModel.getValueAt(row, 0);
        String currentRole = (String) tableModel.getValueAt(row, 3);
        String[] roles = {"Développeur", "Chef", "Manager"}; // Liste simplifiée
        
        String nouveauRole = (String) JOptionPane.showInputDialog(this, "Nouveau rôle :", "Promotion", JOptionPane.QUESTION_MESSAGE, null, roles, currentRole);

        if (nouveauRole != null) {
        	mainFrame.getService().changerRoleUtilisateur(id, nouveauRole);
        	chargerUtilisateurs();
            JOptionPane.showMessageDialog(this, "Rôle mis à jour !");
        }
    }
    
    // --- ACTION : CHANGER STATUT (NOUVEAU) ---
    private void changerStatutAction() {
        int row = usersTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Sélectionnez un utilisateur."); return; }

        String id = (String) tableModel.getValueAt(row, 0);
        String nom = (String) tableModel.getValueAt(row, 1);
        
        // Sécurité
        if (id.equals(mainFrame.getService().getUtilisateurConnecte().getId())) {
            JOptionPane.showMessageDialog(this, "Vous ne pouvez pas désactiver votre propre compte !");
            return;
        }

        int choix = JOptionPane.showOptionDialog(this, "Action sur le compte de " + nom + " :", "Statut Compte", 
                JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, 
                new String[]{"🟢 Activer", "🔴 Désactiver"}, "Activer");
        
        boolean actif = (choix == 0); // 0 = Activer
        
        mainFrame.getService().modifierStatutUtilisateur(id, actif);
        chargerUtilisateurs(); // Rafraîchir pour voir le changement (si on recharge depuis la BDD)
        JOptionPane.showMessageDialog(this, "Statut mis à jour.");
    }

    // --- ACTION : SUPPRIMER ---
    private void supprimerAction() {
        int row = usersTable.getSelectedRow();
        if (row == -1) return;

        String id = (String) tableModel.getValueAt(row, 0);
        if (id.equals(mainFrame.getService().getUtilisateurConnecte().getId())) {
            JOptionPane.showMessageDialog(this, "Impossible de se supprimer soi-même.");
            return;
        }

        if (JOptionPane.showConfirmDialog(this, "Supprimer définitivement cet utilisateur ?", "Danger", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            boolean succes = mainFrame.getService().supprimerUtilisateur(id);
            if (succes) {
                // LOG AUDIT
                mainFrame.getService().logAction("Suppression User", "Suppression de l'utilisateur ID: " + id);
                chargerUtilisateurs();
                JOptionPane.showMessageDialog(this, "Utilisateur supprimé.");
            } else {
                JOptionPane.showMessageDialog(this, "Erreur : Impossible de supprimer (Contraintes BDD).");
            }
        }
    }
}