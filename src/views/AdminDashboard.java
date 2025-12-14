package views;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;
import models.Projet;
import models.Utilisateur;
import models.Developpeur;
import service.JiraService;

public class AdminDashboard extends JPanel {
    private MainFrame mainFrame;
    private JPanel contentPanel;
    private CardLayout contentLayout;
    
    // Modèles de tableaux
    private DefaultTableModel userModel;
    private DefaultTableModel projectModel;
    private JTable userTable;
    private JTable projectTable;

    public AdminDashboard(MainFrame frame) {
        this.mainFrame = frame;
        this.setLayout(new BorderLayout());

        // --- 1. SIDEBAR (Menu Latéral Sombre) ---
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(33, 47, 61)); // Bleu Nuit
        sidebar.setPreferredSize(new Dimension(220, 0));

        JLabel title = new JLabel(" ADMIN SYS");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        sidebar.add(title);

        // Menu Items
        sidebar.add(creerBoutonMenu("📊 Dashboard Global", "STATS"));
        sidebar.add(creerBoutonMenu("👥 Utilisateurs", "USERS"));
        sidebar.add(creerBoutonMenu("🌍 Projets (Super View)", "PROJECTS"));
        sidebar.add(creerBoutonMenu("⚙️ Config & Logs", "CONFIG"));
        
        sidebar.add(Box.createVerticalGlue()); 
        
        JButton logoutBtn = new JButton("Déconnexion");
        logoutBtn.setBackground(new Color(192, 57, 43));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setMaximumSize(new Dimension(200, 40));
        logoutBtn.addActionListener(e -> frame.afficherEcran("LOGIN"));
        sidebar.add(logoutBtn);

        this.add(sidebar, BorderLayout.WEST);

        // --- 2. CONTENU PRINCIPAL (CardLayout) ---
        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);

        contentPanel.add(creerPanneauStats(), "STATS");
        contentPanel.add(creerPanneauUtilisateurs(), "USERS");
        contentPanel.add(creerPanneauProjets(), "PROJECTS");
        contentPanel.add(creerPanneauConfig(), "CONFIG");
        
        this.add(contentPanel, BorderLayout.CENTER);
    }

    // =========================================================================
    // VUE 1 : DASHBOARD STATS
    // =========================================================================
    private JPanel creerPanneauStats() {
        JPanel p = new JPanel(new GridLayout(1, 3, 20, 20));
        p.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        
        int nbUsers = mainFrame.getService().getUtilisateurs().size();
        int nbProjets = mainFrame.getService().getProjets().size();
        
        p.add(creerCarteStat("Utilisateurs", String.valueOf(nbUsers), Color.BLUE));
        p.add(creerCarteStat("Projets Actifs", String.valueOf(nbProjets), new Color(255, 193, 7))); // Or
        p.add(creerCarteStat("Disque", "45%", Color.GRAY));
        
        JPanel wrapper = new JPanel(new BorderLayout());
        JLabel header = new JLabel("Tableau de Bord Système", SwingConstants.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 24));
        header.setBorder(BorderFactory.createEmptyBorder(20,0,20,0));
        wrapper.add(header, BorderLayout.NORTH);
        wrapper.add(p, BorderLayout.CENTER);
        return wrapper;
    }

    // =========================================================================
    // VUE 2 : GESTION UTILISATEURS (CRUCIAL)
    // =========================================================================
    private JPanel creerPanneauUtilisateurs() {
        JPanel p = new JPanel(new BorderLayout());
        
        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCreate = new JButton("+ Créer un Utilisateur");
        btnCreate.setBackground(new Color(0, 102, 204));
        btnCreate.setForeground(Color.WHITE);
        
        btnCreate.addActionListener(e -> {
            // 1. On ouvre le formulaire de création
            new UserFormDialog(mainFrame).setVisible(true); 
            
            // 2. Une fois fermé, on rafraîchit simplement le tableau de l'Admin
            rafraichirUsers();
            
            // ⚠️ ASSUREZ-VOUS QU'IL N'Y A RIEN D'AUTRE ICI !
            // Surtout pas de "new GestionUsersDialog(...)"
        });
        
        // --- NOUVEAU BOUTON : MODIFIER ---
        JButton btnEdit = new JButton("✏️ Modifier");
        btnEdit.setBackground(new Color(255, 140, 0)); // Orange
        btnEdit.setForeground(Color.WHITE);
        btnEdit.addActionListener(e -> {
            int row = userTable.getSelectedRow();
            if(row == -1) {
                JOptionPane.showMessageDialog(this, "Veuillez sélectionner un utilisateur à modifier.");
                return;
            }
            String id = (String) userModel.getValueAt(row, 0);
            
            // On récupère l'objet utilisateur complet
            Utilisateur u = mainFrame.getService().getUtilisateurParId(id);
            
            if(u != null) {
                // On ouvre le formulaire AVEC l'utilisateur (Mode Édition)
                new UserFormDialog(mainFrame, u).setVisible(true);
                rafraichirUsers(); // On met à jour le tableau au retour
            }
        });
        
        JButton btnRole = new JButton("👑 Rôle");
        btnRole.setBackground(new Color(255, 215, 0));
        btnRole.setToolTipText("Promouvoir ou Rétrograder (Admin/Chef/Dev)");
        btnRole.addActionListener(e -> actionChangerRole());

        JButton btnStatus = new JButton("⚡ Activer/Désactiver");
        btnStatus.setBackground(new Color(50, 50, 50));
        btnStatus.setForeground(Color.WHITE);
        btnStatus.addActionListener(e -> actionChangerStatutCompte());

        JButton btnDelete = new JButton("✖ Supprimer");
        btnDelete.setBackground(Color.RED);
        btnDelete.setForeground(Color.WHITE);
        btnDelete.addActionListener(e -> actionSupprimerUser());

        toolbar.add(btnCreate);
        toolbar.add(btnEdit); // On l'ajoute à la barre
        toolbar.add(btnRole);
        toolbar.add(btnStatus);
        toolbar.add(btnDelete);
        p.add(toolbar, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Nom", "Email", "Rôle", "Statut"};
        userModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        userTable = new JTable(userModel);
        p.add(new JScrollPane(userTable), BorderLayout.CENTER);
        
        rafraichirUsers();
        return p;
    }

    // =========================================================================
    // VUE 3 : SUPER VUE PROJETS (GLOBAL VIEW)
    // =========================================================================
    private JPanel creerPanneauProjets() {
        JPanel p = new JPanel(new BorderLayout());
        
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.add(new JLabel("<html><h2>🌍 Vue Globale des Projets</h2></html>"));
        JButton btnRefresh = new JButton("Actualiser");
        btnRefresh.addActionListener(e -> rafraichirProjets());
        header.add(btnRefresh);
        
        JButton btnNuke = new JButton("🗑️ Forcer Suppression");
        btnNuke.setBackground(new Color(200, 0, 0));
        btnNuke.setForeground(Color.WHITE);
        btnNuke.addActionListener(e -> actionSupprimerProjetGlobal());
        header.add(btnNuke);
        
        p.add(header, BorderLayout.NORTH);

        String[] cols = {"ID Projet", "Nom", "Manager (Chef)", "Nb Tâches"};
        projectModel = new DefaultTableModel(cols, 0);
        projectTable = new JTable(projectModel);
        p.add(new JScrollPane(projectTable), BorderLayout.CENTER);
        
        rafraichirProjets();
        return p;
    }

    // =========================================================================
    // VUE 4 : CONFIG & LOGS
    // =========================================================================
    private JPanel creerPanneauConfig() {
        JPanel p = new JPanel(new BorderLayout());
        
        JTextArea logsArea = new JTextArea();
        logsArea.setEditable(false);
        logsArea.setBackground(Color.BLACK);
        logsArea.setForeground(Color.GREEN);
        logsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logsArea.setText(
            "[SYSTEM] Démarrage du serveur...\n" +
            "[AUDIT] Admin s'est connecté à 10:00\n" +
            "[AUDIT] Nouveau projet 'App Mobile' créé par Chef Yassir\n" +
            "[SECURITY] Tentative de connexion échouée (IP: 192.168.1.55)\n" +
            "[SYSTEM] Backup de la base de données effectué.\n" +
            "[AUDIT] Utilisateur 'Dev Java' ajouté au projet 'Refonte Web'"
        );
        
        JPanel configPanel = new JPanel(new GridLayout(4, 1));
        configPanel.setBorder(BorderFactory.createTitledBorder("Paramètres Globaux"));
        configPanel.add(new JCheckBox("Autoriser les inscriptions publiques", false));
        configPanel.add(new JCheckBox("Mode Maintenance", false));
        configPanel.add(new JCheckBox("Forcer HTTPS", true));
        configPanel.add(new JButton("Sauvegarder Configuration"));

        p.add(new JScrollPane(logsArea), BorderLayout.CENTER);
        p.add(configPanel, BorderLayout.SOUTH);
        return p;
    }

    // --- LOGIQUE & ACTIONS ---

    private void rafraichirUsers() {
        userModel.setRowCount(0);
        List<Utilisateur> users = mainFrame.getService().getUtilisateurs();
        for(Utilisateur u : users) {
            String role = (u instanceof Developpeur) ? ((Developpeur)u).getSpecialite() : "User";
            // Simulation du statut Actif (si vous n'avez pas le boolean actif, on met "Actif" par défaut)
            String statut = u.isActif() ? "🟢 Actif" : "🔴 Désactivé";
            userModel.addRow(new Object[]{u.getId(), u.getNomComplet(), u.getEmail(), role, statut});
        }
    }

    private void rafraichirProjets() {
        projectModel.setRowCount(0);
        // L'Admin voit TOUT, on ne filtre pas par ID
        Map<String, Projet> projets = mainFrame.getService().getProjets();
        for(Projet p : projets.values()) {
            String managerName = (p.getManager() != null) ? p.getManager().getNomComplet() : "Aucun";
            projectModel.addRow(new Object[]{p.getId(), p.getNom(), managerName, p.getBacklog().size()});
        }
    }

    private void actionChangerRole() {
        int row = userTable.getSelectedRow();
        if(row == -1) return;
        String id = (String) userModel.getValueAt(row, 0);
        String currentRole = (String) userModel.getValueAt(row, 3);
        
        String[] roles = {"Developpeur", "Java Dev", "Chef", "Chef de Projet", "Manager"};
        String newRole = (String) JOptionPane.showInputDialog(this, "Nouveau rôle :", "Promotion/Rétrogradation", JOptionPane.QUESTION_MESSAGE, null, roles, currentRole);
        
        if(newRole != null) {
            // Appel au service pour update SQL (Simulé ici si méthode manquante)
            mainFrame.getService().updateUserRole(id, newRole); 
            JOptionPane.showMessageDialog(this, "Rôle mis à jour !");
            rafraichirUsers();
        }
    }
    
    private void actionChangerStatutCompte() {
        int row = userTable.getSelectedRow();
        if(row == -1) return;
        String id = (String) userModel.getValueAt(row, 0);
        String currentStatus = (String) userModel.getValueAt(row, 4);
        
        boolean estActif = currentStatus.contains("Actif");
        String action = estActif ? "Désactiver" : "Activer";
        
        int confirm = JOptionPane.showConfirmDialog(this, "Voulez-vous " + action + " ce compte ?");
        if(confirm == JOptionPane.YES_OPTION) {
            // On inverse le statut
            mainFrame.getService().updateUserStatus(id, !estActif);
            rafraichirUsers();
        }
    }

    private void actionSupprimerUser() {
        int row = userTable.getSelectedRow();
        if(row == -1) return;
        String id = (String) userModel.getValueAt(row, 0);
        if(JOptionPane.showConfirmDialog(this, "Supprimer définitivement cet utilisateur ?") == JOptionPane.YES_OPTION) {
            mainFrame.getService().supprimerUtilisateur(id);
            rafraichirUsers();
        }
    }

    private void actionSupprimerProjetGlobal() {
        int row = projectTable.getSelectedRow();
        if(row == -1) return;
        String id = (String) projectModel.getValueAt(row, 0);
        if(JOptionPane.showConfirmDialog(this, "⚠️ SUPER ADMIN : Supprimer ce projet et toutes ses données ?") == JOptionPane.YES_OPTION) {
            mainFrame.getService().supprimerProjet(id);
            rafraichirProjets();
        }
    }

    // --- UTILITAIRES ---
    private JButton creerBoutonMenu(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(200, 45));
        btn.setBackground(new Color(33, 47, 61));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.addActionListener(e -> contentLayout.show(contentPanel, cardName));
        return btn;
    }
    
    private JPanel creerCarteStat(String titre, String val, Color c) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(c);
        JLabel lTitre = new JLabel(titre, SwingConstants.CENTER); 
        lTitre.setForeground(Color.WHITE); lTitre.setFont(new Font("Arial", Font.BOLD, 14));
        JLabel lVal = new JLabel(val, SwingConstants.CENTER); 
        lVal.setForeground(Color.WHITE); lVal.setFont(new Font("Arial", Font.BOLD, 36));
        
        card.add(lTitre, BorderLayout.NORTH);
        card.add(lVal, BorderLayout.CENTER);
        return card;
    }
}