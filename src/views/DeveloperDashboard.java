package views;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import models.Projet;
import models.Tache;
import models.Utilisateur;
import com.jira.enums.Status;
import service.JiraService;

public class DeveloperDashboard extends JPanel {
    private MainFrame mainFrame;
    private JComboBox<String> projectCombo;
    private JTable tasksTable;
    private DefaultTableModel tableModel;

    public DeveloperDashboard(MainFrame frame) {
        this.mainFrame = frame;
        this.setLayout(new BorderLayout());

        // --- SIDEBAR ---
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createMatteBorder(0,0,0,1, Color.LIGHT_GRAY));
        sidebar.setPreferredSize(new Dimension(160, 0));
        
        JLabel title = new JLabel(" DEV SPACE");
        title.setFont(new Font("Consolas", Font.BOLD, 18));
        title.setForeground(new Color(0, 153, 0));
        title.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        sidebar.add(title);
        
        sidebar.add(new JLabel("  My Workspace"));
        sidebar.add(Box.createVerticalStrut(10));
        
        JButton btnRefresh = new JButton("🔄 Actualiser");
        btnRefresh.addActionListener(e -> rafraichirDonnees());
        sidebar.add(btnRefresh);
        
        sidebar.add(Box.createVerticalGlue());
        JButton logout = new JButton("Déconnexion");
        logout.addActionListener(e -> frame.afficherEcran("LOGIN"));
        sidebar.add(logout);
        this.add(sidebar, BorderLayout.WEST);

        // --- CONTENU CENTRAL ---
        JPanel centerPanel = new JPanel(new BorderLayout());
        
        // A. TOOLBAR
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setBackground(new Color(245, 245, 245));
        
        toolbar.add(new JLabel("Projet :"));
        projectCombo = new JComboBox<>();
        chargerMesProjets(); 
        projectCombo.addActionListener(e -> rafraichirDonnees());
        toolbar.add(projectCombo);
        




        // NOUVEAU BOUTON : VOIR SPRINT
        JButton btnViewSprint = new JButton("📅 Voir Sprints");
        btnViewSprint.setToolTipText("Voir le calendrier des Sprints");
        btnViewSprint.addActionListener(e -> {
            Projet p = getProjetSelectionne();
            if(p!=null) new SprintListDialog(mainFrame, p.getId()).setVisible(true);
        });
        toolbar.add(btnViewSprint);
        // ---------------------

        centerPanel.add(toolbar, BorderLayout.NORTH);

        // B. TABLEAU
        String[] cols = {"ID", "Titre", "Priorité", "Assigné à", "Statut"};
        tableModel = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int row, int col) { return false; } };
        tasksTable = new JTable(tableModel);
        centerPanel.add(new JScrollPane(tasksTable), BorderLayout.CENTER);

        // C. ACTIONS
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        
        JButton btnStatus = new JButton("Changer Statut");
        btnStatus.setBackground(new Color(173, 216, 230));
        btnStatus.addActionListener(e -> actionChangerStatut());
        actionsPanel.add(btnStatus);
        
        JButton btnComment = new JButton("💬 Commenter");
        btnComment.addActionListener(e -> actionCommenter());
        actionsPanel.add(btnComment);
        
        JButton btnFile = new JButton("📎 Fichiers");
        btnFile.addActionListener(e -> actionFichiers());
        actionsPanel.add(btnFile);

        centerPanel.add(actionsPanel, BorderLayout.SOUTH);
        this.add(centerPanel, BorderLayout.CENTER);
        rafraichirDonnees();
    }

    // --- LOGIQUE METIER (Inchangée) ---
    private void chargerMesProjets() {
        projectCombo.removeAllItems();
        Utilisateur moi = mainFrame.getService().getUtilisateurConnecte();
        JiraService service = mainFrame.getService();
        for(Projet p : service.getProjets().values()) {
            boolean estMembre = service.estMembreDuProjet(p.getId(), moi.getId());
            boolean estManager = p.getManager() != null && p.getManager().getId().equals(moi.getId());
            boolean aUneTache = p.getBacklog().stream().anyMatch(t -> t.getAssignee() != null && t.getAssignee().getId().equals(moi.getId()));
            if (estMembre || estManager || aUneTache) projectCombo.addItem(p.getNom());
        }
    }
    private void rafraichirDonnees() {
        tableModel.setRowCount(0); Projet p = getProjetSelectionne(); if(p == null) return;
        for(Tache t : p.getBacklog()) {
            String assigne = (t.getAssignee() != null) ? t.getAssignee().getNomComplet() : "Non assigné";
            tableModel.addRow(new Object[]{t.getId().substring(0, 8), t.getTitre(), t.getPriorite(), assigne, t.getStatut()});
        }
    }
    private void actionCreerSprint() { Projet p = getProjetSelectionne(); if(p != null) new SprintDialog(mainFrame, p.getId()).setVisible(true); else JOptionPane.showMessageDialog(this, "Sélectionnez un projet."); }
    private void actionChangerStatut() {
        Tache t = getSelectedTask(); if(t == null) return;
        Utilisateur moi = mainFrame.getService().getUtilisateurConnecte();
        if (t.getAssignee() == null || !t.getAssignee().getId().equals(moi.getId())) { JOptionPane.showMessageDialog(this, "Accès Refusé : Tâche non assignée à vous."); return; }
        Status[] choix = {Status.A_FAIRE, Status.EN_COURS, Status.TERMINE}; 
        Status newStatus = (Status) JOptionPane.showInputDialog(this, "Nouveau Statut :", "Workflow", JOptionPane.QUESTION_MESSAGE, null, choix, t.getStatut());
        if(newStatus != null) { mainFrame.getService().changerStatutTache(t.getId(), newStatus); rafraichirDonnees(); }
    }
    private void actionCommenter() { Tache t = getSelectedTask(); if(t != null) new CommentsDialog(mainFrame, t.getId()).setVisible(true); }
    private void actionFichiers() { Tache t = getSelectedTask(); if(t != null) new AttachmentsDialog(mainFrame, t.getId()).setVisible(true); }
    private Projet getProjetSelectionne() { String nom = (String) projectCombo.getSelectedItem(); if(nom == null) return null; for(Projet p : mainFrame.getService().getProjets().values()) if(p.getNom().equals(nom)) return p; return null; }
    private Tache getSelectedTask() { int row = tasksTable.getSelectedRow(); if(row == -1) { JOptionPane.showMessageDialog(this, "Sélectionnez une tâche."); return null; } String idVisuel = (String) tableModel.getValueAt(row, 0); Projet p = getProjetSelectionne(); for(Tache t : p.getBacklog()) if(t.getId().startsWith(idVisuel)) return t; return null; }
}