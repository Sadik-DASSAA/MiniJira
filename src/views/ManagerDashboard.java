package views;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import models.Projet;
import models.Tache;
import models.Utilisateur;
import com.jira.enums.Status;

public class ManagerDashboard extends JPanel {
    private MainFrame mainFrame;
    private JComboBox<String> projectCombo;
    private DefaultTableModel kanbanModel;
    private DefaultTableModel backlogModel;
    private JTable kTable;       
    private JTable backlogTable; 

    public ManagerDashboard(MainFrame frame) {
        this.mainFrame = frame;
        this.setLayout(new BorderLayout());

        // --- SIDEBAR ---
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(240, 240, 240)); 
        sidebar.setPreferredSize(new Dimension(200, 0));
        
        JLabel title = new JLabel(" PILOTAGE");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(new Color(75, 0, 130));
        title.setBorder(BorderFactory.createEmptyBorder(20,10,20,10));
        sidebar.add(title);
        
        sidebar.add(creerLabelMenu("📌 Vue d'ensemble"));
        sidebar.add(creerLabelMenu("🏃 Sprint Actif"));
        sidebar.add(creerLabelMenu("📥 Backlog"));
        sidebar.add(Box.createVerticalStrut(20));
        
        JButton btnStats = new JButton("📊 Reporting / Stats");
        btnStats.setBackground(new Color(100, 149, 237));
        btnStats.setForeground(Color.WHITE);
        btnStats.setMaximumSize(new Dimension(180, 35));

        // --- LA LIGNE IMPORTANTE ---
        btnStats.addActionListener(e -> new StatsDialog(mainFrame).setVisible(true));
        // --------------------------

        sidebar.add(btnStats);
        
        sidebar.add(Box.createVerticalGlue());
        JButton logout = new JButton("Déconnexion");
        logout.addActionListener(e -> frame.afficherEcran("LOGIN"));
        sidebar.add(logout);
        this.add(sidebar, BorderLayout.WEST);

        // --- CONTENU CENTRAL ---
        JPanel center = new JPanel(new BorderLayout());
        
        // A. TOOLBAR
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createMatteBorder(0,0,1,0, Color.LIGHT_GRAY));
        
        projectCombo = new JComboBox<>();
        chargerProjets();
        projectCombo.addActionListener(e -> rafraichirDonnees());
        toolbar.add(new JLabel("Projet :"));
        toolbar.add(projectCombo);
        
        JButton btnNewProj = new JButton("+");
        btnNewProj.addActionListener(e -> { new ProjectFormDialog(frame).setVisible(true); chargerProjets(); });
        toolbar.add(btnNewProj);

        JButton btnEditProj = new JButton("✏️");
        btnEditProj.addActionListener(e -> editerProjet());
        toolbar.add(btnEditProj);

        JButton btnDelProj = new JButton("🗑️");
        btnDelProj.setBackground(new Color(255, 200, 200));
        btnDelProj.addActionListener(e -> supprimerProjet());
        toolbar.add(btnDelProj);

        toolbar.add(new JSeparator(SwingConstants.VERTICAL));

        JButton btnInvite = new JButton("➕ Membre");
        btnInvite.setBackground(new Color(144, 238, 144));
        btnInvite.addActionListener(e -> inviterMembre());
        toolbar.add(btnInvite);
        
        JButton btnRemove = new JButton("➖ Exclure");
        btnRemove.setBackground(new Color(255, 182, 193));
        btnRemove.addActionListener(e -> retirerMembre());
        toolbar.add(btnRemove);

        // --- SECTION SPRINT (Créer ET Voir) ---
        JButton btnSprint = new JButton("🏃 Créer Sprint");
        btnSprint.addActionListener(e -> { 
            Projet p = getProjetSelectionne();
            if(p!=null) new SprintDialog(frame, p.getId()).setVisible(true);
        });
        toolbar.add(btnSprint);

        // NOUVEAU BOUTON : VOIR LISTE
        JButton btnListSprint = new JButton("📅 Liste");
        btnListSprint.setToolTipText("Voir le calendrier des Sprints");
        btnListSprint.addActionListener(e -> {
            Projet p = getProjetSelectionne();
            if(p!=null) new SprintListDialog(frame, p.getId()).setVisible(true);
        });
        toolbar.add(btnListSprint);
        // --------------------------------------

        center.add(toolbar, BorderLayout.NORTH);

        // B. TABLES
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        String[] kCols = {"ID", "Titre", "Assigné à", "Statut"};
        kanbanModel = new DefaultTableModel(kCols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        kTable = new JTable(kanbanModel);
        JPanel kPanel = new JPanel(new BorderLayout());
        kPanel.add(new JLabel("  TASKS EN COURS (Sprint)"), BorderLayout.NORTH);
        kPanel.add(new JScrollPane(kTable), BorderLayout.CENTER);
        split.setTopComponent(kPanel);

        String[] bCols = {"ID", "Titre", "Priorité", "Assigné à", "Statut"};
        backlogModel = new DefaultTableModel(bCols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        backlogTable = new JTable(backlogModel);
        JPanel bPanel = new JPanel(new BorderLayout());
        bPanel.add(new JLabel("  BACKLOG (À faire)"), BorderLayout.NORTH);
        bPanel.add(new JScrollPane(backlogTable), BorderLayout.CENTER);
        split.setBottomComponent(bPanel);
        split.setDividerLocation(300);
        center.add(split, BorderLayout.CENTER);

        // C. ACTIONS TÂCHES
        JPanel taskActions = new JPanel(new FlowLayout(FlowLayout.CENTER));
        taskActions.setBackground(new Color(245, 245, 245));

        JButton btnAddTicket = new JButton("📄 Nouvelle Tâche");
        btnAddTicket.addActionListener(e -> { new TicketFormDialog(frame).setVisible(true); rafraichirDonnees(); });
        taskActions.add(btnAddTicket);

        JButton btnComments = new JButton("💬 Chat");
        btnComments.addActionListener(e -> ouvrirChat());
        taskActions.add(btnComments);
        
        JButton btnFiles = new JButton("📎 Fichiers");
        btnFiles.addActionListener(e -> ouvrirFichiers());
        taskActions.add(btnFiles);

        JButton btnAssign = new JButton("👤 Assigner");
        btnAssign.addActionListener(e -> assignerTacheAction());
        taskActions.add(btnAssign);

        JButton btnValidate = new JButton("✅ Valider");
        btnValidate.setBackground(new Color(173, 255, 47));
        btnValidate.addActionListener(e -> validerTacheAction());
        taskActions.add(btnValidate);

        JButton btnDelTask = new JButton("🗑️");
        btnDelTask.setForeground(Color.RED);
        btnDelTask.addActionListener(e -> supprimerTacheAction());
        taskActions.add(btnDelTask);

        center.add(taskActions, BorderLayout.SOUTH);
        this.add(center, BorderLayout.CENTER);
        rafraichirDonnees();
    }

    // --- LOGIQUE METIER (Inchangée) ---
    private void chargerProjets() {
        projectCombo.removeAllItems();
        Utilisateur moi = mainFrame.getService().getUtilisateurConnecte();
        for(Projet p : mainFrame.getService().getProjets().values()) {
            if(p.getManager() != null && p.getManager().getId().equals(moi.getId())) {
                projectCombo.addItem(p.getNom());
            }
        }
    }
    private void rafraichirDonnees() {
        kanbanModel.setRowCount(0); backlogModel.setRowCount(0);
        Projet p = getProjetSelectionne(); if(p == null) return;
        for(Tache t : p.getBacklog()) {
            String assigne = (t.getAssignee()!=null) ? t.getAssignee().getNomComplet() : "Non assigné";
            Object[] row = {t.getId().substring(0,8), t.getTitre(), assigne, t.getStatut()};
            if (t.getStatut() == Status.A_FAIRE) backlogModel.addRow(new Object[]{t.getId().substring(0,8), t.getTitre(), t.getPriorite(), assigne, t.getStatut()});
            else kanbanModel.addRow(row);
        }
    }
    private void ouvrirChat() { Tache t = getSelectedTask(); if(t != null) new CommentsDialog(mainFrame, t.getId()).setVisible(true); }
    private void ouvrirFichiers() { Tache t = getSelectedTask(); if(t != null) new AttachmentsDialog(mainFrame, t.getId()).setVisible(true); }
    private Projet getProjetSelectionne() {
        String nom = (String) projectCombo.getSelectedItem();
        if(nom == null) return null;
        for(Projet p : mainFrame.getService().getProjets().values()) if(p.getNom().equals(nom)) return p;
        return null;
    }
    private Tache getSelectedTask() {
        JTable target = null;
        if(kTable.getSelectedRow() != -1) target = kTable; else if(backlogTable.getSelectedRow() != -1) target = backlogTable;
        if(target == null) { JOptionPane.showMessageDialog(this, "Sélectionnez une tâche."); return null; }
        String idVisuel = (String) target.getValueAt(target.getSelectedRow(), 0);
        Projet p = getProjetSelectionne(); for(Tache t : p.getBacklog()) if(t.getId().startsWith(idVisuel)) return t;
        return null;
    }
    private void editerProjet() { Projet p = getProjetSelectionne(); if(p!=null) { String n = JOptionPane.showInputDialog(this, "Renommer :", p.getNom()); if(n!=null) { p.setNom(n); chargerProjets(); }}}
    private void supprimerProjet() { Projet p = getProjetSelectionne(); if(p!=null && JOptionPane.showConfirmDialog(this,"Supprimer ?")==0) { mainFrame.getService().supprimerProjet(p.getId()); chargerProjets(); }}
    private void inviterMembre() {
        Projet p = getProjetSelectionne();
        if(p != null) {
            // CORRECTION : On passe l'ID du projet et le mainFrame
            new SelectionMembreDialog(mainFrame, p.getId()).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un projet d'abord.");
        }
    }    private void retirerMembre() { Projet p = getProjetSelectionne(); if(p==null) return; java.util.List<Utilisateur> m = mainFrame.getService().getMembresDuProjet(p.getId()); Utilisateur u = (Utilisateur) JOptionPane.showInputDialog(this, "Retirer:", "Choix", 1, null, m.toArray(), null); if(u!=null) mainFrame.getService().retirerMembreDuProjet(p.getId(), u.getId()); }
    private void assignerTacheAction() { Tache t = getSelectedTask(); if(t==null) return; java.util.List<Utilisateur> d = mainFrame.getService().getDeveloppeursSeulement(); Utilisateur u = (Utilisateur) JOptionPane.showInputDialog(this, "Assigner:", "Choix", 1, null, d.toArray(), null); if(u!=null) { mainFrame.getService().assignerTacheGlobale(t.getId(), u); rafraichirDonnees(); }}
    private void validerTacheAction() { Tache t = getSelectedTask(); if(t!=null && JOptionPane.showConfirmDialog(this, "Valider ?")==0) { mainFrame.getService().changerStatutTache(t.getId(), Status.TERMINE); rafraichirDonnees(); }}
    private void supprimerTacheAction() { Tache t = getSelectedTask(); if(t!=null && JOptionPane.showConfirmDialog(this, "Supprimer ?")==0) { Projet p = getProjetSelectionne(); p.getBacklog().remove(t); rafraichirDonnees(); }}
    private JLabel creerLabelMenu(String t) { JLabel l=new JLabel(t); l.setBorder(BorderFactory.createEmptyBorder(5,0,5,0)); return l; }
}