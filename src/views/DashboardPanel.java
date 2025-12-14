package views;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

import service.JiraService;
import models.Projet;
import models.Tache;
import models.Utilisateur;
import models.Developpeur; 
import com.jira.enums.Status; 

public class DashboardPanel extends JPanel {

    private MainFrame mainFrame;
    private JLabel welcomeLabel;
    private JComboBox<String> projectSelector; 
    private JTable tasksTable; 
    private DefaultTableModel tableModel; 

    // Boutons Admin / Chef
    private JButton newProjetBtn;
    private JButton delProjetBtn;
    private JButton usersBtn;
    private JButton sprintBtn;
    private JButton assignBtn;
    private JButton inviteBtn;
    private JButton removeMemberBtn; 

    // Boutons Opérationnels
    private JButton statusBtn;
    private JButton delTaskBtn;

    public DashboardPanel(MainFrame frame) {
        this.mainFrame = frame;
        this.setLayout(new BorderLayout());

        // 1. TOP PANEL
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(Color.LIGHT_GRAY);

        welcomeLabel = new JLabel("Bienvenue !");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.add(welcomeLabel);
        topPanel.add(new JLabel("  |  Projet : "));

        projectSelector = new JComboBox<>();
        projectSelector.setPreferredSize(new Dimension(200, 25));
        projectSelector.addActionListener(e -> chargerTableauSelonProjet());
        topPanel.add(projectSelector);

        // --- ACTIONS PROJET ---
        delProjetBtn = new JButton("🗑️ Projet");
        delProjetBtn.setBackground(Color.RED);
        delProjetBtn.setForeground(Color.WHITE);
        delProjetBtn.setToolTipText("Supprimer ce projet");
        delProjetBtn.addActionListener(e -> supprimerProjetAction());
        topPanel.add(delProjetBtn);

        newProjetBtn = new JButton("+ Projet");
        newProjetBtn.addActionListener(e -> {
            new ProjectFormDialog(mainFrame).setVisible(true);
            chargerDonnees();
        });
        topPanel.add(newProjetBtn);

        // --- GESTION ÉQUIPE ---
        inviteBtn = new JButton("➕ Membre");
        inviteBtn.setBackground(new Color(60, 179, 113)); 
        inviteBtn.setForeground(Color.WHITE);
        inviteBtn.addActionListener(e -> inviterMembreAction());
        topPanel.add(inviteBtn);

        removeMemberBtn = new JButton("➖ Membre");
        removeMemberBtn.setBackground(new Color(205, 92, 92)); 
        removeMemberBtn.setForeground(Color.WHITE);
        removeMemberBtn.addActionListener(e -> retirerMembreAction());
        topPanel.add(removeMemberBtn);

        usersBtn = new JButton("👥 Users"); 
        usersBtn.setForeground(new Color(139, 0, 0));
        usersBtn.addActionListener(e -> new GestionUsersDialog(mainFrame).setVisible(true));
        topPanel.add(usersBtn);

        JButton logoutBtn = new JButton("Déconnexion");
        logoutBtn.addActionListener(e -> mainFrame.afficherEcran("LOGIN"));
        topPanel.add(logoutBtn);

        this.add(topPanel, BorderLayout.NORTH);

        // 2. CENTER (TABLEAU)
        String[] columns = {"ID", "Titre", "Statut", "Priorité", "Assigné à"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tasksTable = new JTable(tableModel);
        this.add(new JScrollPane(tasksTable), BorderLayout.CENTER);

        // 3. BOTTOM PANEL
        JPanel bottomPanel = new JPanel();
        
        JButton refreshBtn = new JButton("Actualiser");
        refreshBtn.addActionListener(e -> chargerDonnees());
        bottomPanel.add(refreshBtn);

        statusBtn = new JButton("Changer Statut");
        statusBtn.setBackground(Color.ORANGE);
        statusBtn.addActionListener(e -> changerStatutAction());
        bottomPanel.add(statusBtn);

        delTaskBtn = new JButton("🗑️ Tâche");
        delTaskBtn.setBackground(new Color(255, 99, 71));
        delTaskBtn.setForeground(Color.WHITE);
        delTaskBtn.addActionListener(e -> supprimerTacheAction());
        bottomPanel.add(delTaskBtn);

        assignBtn = new JButton("Assigner à...");
        assignBtn.setBackground(new Color(70, 130, 180));
        assignBtn.setForeground(Color.WHITE);
        assignBtn.addActionListener(e -> assignerMembreAction());
        bottomPanel.add(assignBtn);

        JButton addTicketBtn = new JButton("Nouveau Ticket");
        addTicketBtn.addActionListener(e -> {
            new TicketFormDialog(mainFrame).setVisible(true);
            chargerDonnees();
        });
        bottomPanel.add(addTicketBtn);

        JButton commentsBtn = new JButton("💬 Chat");
        commentsBtn.addActionListener(e -> {
            int row = tasksTable.getSelectedRow();
            if (row != -1) {
                String idVisuel = (String) tableModel.getValueAt(row, 0);
                String idComplet = trouverIdComplet(idVisuel);
                if (idComplet != null) new CommentsDialog(mainFrame, idComplet).setVisible(true);
            } else JOptionPane.showMessageDialog(this, "Sélectionnez une tâche.");
        });
        bottomPanel.add(commentsBtn);

     // Dans views/DashboardPanel.java (Bottom Panel)

        // ... bouton stats ...

        // PANEL SPRINT (Pour regrouper Créer et Voir)
        JPanel sprintPanel = new JPanel(new GridLayout(1, 2, 5, 0));
        
        // 1. Bouton Créer (Existant)
        sprintBtn = new JButton("🏃 Créer Sprint");
        sprintBtn.setBackground(new Color(230, 230, 250));
        sprintBtn.addActionListener(e -> {
            String nomProjet = (String) projectSelector.getSelectedItem();
            if (nomProjet == null || nomProjet.equals("TOUS MES PROJETS") || nomProjet.equals("Aucun projet assigné")) {
                JOptionPane.showMessageDialog(this, "Sélectionnez un projet spécifique.");
                return;
            }
            String idProjet = null;
            for (Projet p : mainFrame.getService().getProjets().values()) {
                if (p.getNom().equals(nomProjet)) { idProjet = p.getId(); break; }
            }
            if (idProjet != null) new SprintDialog(mainFrame, idProjet).setVisible(true);
        });
        
        // 2. Bouton VOIR (Nouveau)
        JButton viewSprintBtn = new JButton("📅 Liste");
        viewSprintBtn.setBackground(new Color(230, 230, 250));
        viewSprintBtn.setToolTipText("Voir les dates des sprints");
        viewSprintBtn.addActionListener(e -> {
            String nomProjet = (String) projectSelector.getSelectedItem();
            if (nomProjet == null || nomProjet.equals("TOUS MES PROJETS") || nomProjet.equals("Aucun projet assigné")) {
                JOptionPane.showMessageDialog(this, "Sélectionnez un projet spécifique.");
                return;
            }
            // Retrouver l'ID
            String idProjet = null;
            for (Projet p : mainFrame.getService().getProjets().values()) {
                if (p.getNom().equals(nomProjet)) { idProjet = p.getId(); break; }
            }
            if (idProjet != null) new SprintListDialog(mainFrame, idProjet).setVisible(true);
        });

        // On ajoute les deux boutons au panel
        sprintPanel.add(sprintBtn);
        sprintPanel.add(viewSprintBtn);
        
        // On ajoute le panel au bas
        bottomPanel.add(sprintPanel);
        

        
        JButton attachBtn = new JButton("📎 Fichiers");
        attachBtn.setBackground(Color.LIGHT_GRAY);
        attachBtn.addActionListener(e -> {
            int row = tasksTable.getSelectedRow();
            if (row != -1) {
                String idVisuel = (String) tableModel.getValueAt(row, 0);
                String idComplet = trouverIdComplet(idVisuel);
                Tache laTache = trouverTacheParIdVisuel(idVisuel);

                if (idComplet != null && laTache != null) {
                    Utilisateur moi = mainFrame.getService().getUtilisateurConnecte();
                    boolean estChef = estChefOuManager(moi);

                    if (laTache.getStatut() == Status.FERME && !estChef) {
                        JOptionPane.showMessageDialog(this, "⛔ Impossible d'ajouter des fichiers : La tâche est FERMÉE.", "Verrouillé", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    new AttachmentsDialog(mainFrame, idComplet).setVisible(true);
                } else JOptionPane.showMessageDialog(this, "Erreur : Tâche introuvable.");
            } else JOptionPane.showMessageDialog(this, "Sélectionnez une tâche.");
        });
        bottomPanel.add(attachBtn);

        this.add(bottomPanel, BorderLayout.SOUTH);
        applySecurityPermissions();
    }

    // --- SÉCURITÉ & RÔLES ---
    private void applySecurityPermissions() {
        Utilisateur user = mainFrame.getService().getUtilisateurConnecte();
        if (user == null) return;
        boolean estChef = estChefOuManager(user);

        if (estChef) {
            activerBoutonsChef(true);
            // Seul le Manager global voit le bouton Users
            String role = (user instanceof Developpeur) ? ((Developpeur)user).getSpecialite() : "";
            usersBtn.setVisible("Manager".equalsIgnoreCase(role));
        } else {
            activerBoutonsChef(false);
            usersBtn.setVisible(false);
        }
    }

    private void activerBoutonsChef(boolean actif) {
        newProjetBtn.setVisible(actif);
        delProjetBtn.setVisible(actif);
        sprintBtn.setVisible(actif);
        assignBtn.setVisible(actif);
        inviteBtn.setVisible(actif);
        removeMemberBtn.setVisible(actif);
    }
    
    private boolean estChefOuManager(Utilisateur u) {
        if (u instanceof Developpeur) {
            String r = ((Developpeur) u).getSpecialite();
            return "Manager".equalsIgnoreCase(r) || "Chef".equalsIgnoreCase(r) || "Chef de Projet".equalsIgnoreCase(r);
        }
        return false;
    }

 // Dans views/DashboardPanel.java

    // --- CHARGEMENT DONNÉES (FILTRE STRICT) ---
    public void chargerDonnees() {
        JiraService service = mainFrame.getService();
        Utilisateur moi = service.getUtilisateurConnecte();
        if (moi == null) return;

        welcomeLabel.setText("Espace de : " + moi.getNomComplet());
        applySecurityPermissions();

        // On vide et on prépare la liste déroulante
        var listeners = projectSelector.getActionListeners();
        for(var l : listeners) projectSelector.removeActionListener(l);
        projectSelector.removeAllItems();

        // Option "Tous mes projets" (au lieu de TOUS LES PROJETS global)
        projectSelector.addItem("TOUS MES PROJETS");

        int count = 0;
        for (Projet p : service.getProjets().values()) {
            boolean visible = false;

            // RÈGLE 1 : Je suis le RESPONSABLE (Chef ou Manager qui a créé le projet)
            if (p.getManager() != null && p.getManager().getId().equals(moi.getId())) {
                visible = true;
            }
            // RÈGLE 2 : Je suis un MEMBRE invité (Dev)
            else if (service.estMembreDuProjet(p.getId(), moi.getId())) {
                visible = true;
            }

            // Si le projet me concerne, je l'ajoute à la liste
            if (visible) {
                projectSelector.addItem(p.getNom());
                count++;
            }
        }

        // Si la liste ne contient que "TOUS MES PROJETS" mais qu'il n'y a pas de vrais projets
        if (count == 0) {
            projectSelector.removeAllItems();
            projectSelector.addItem("Aucun projet assigné");
        }

        for(var l : listeners) projectSelector.addActionListener(l);
        chargerTableauSelonProjet();
    }

    private void chargerTableauSelonProjet() {
        tableModel.setRowCount(0);
        String selection = (String) projectSelector.getSelectedItem();
        if (selection == null || selection.equals("Aucun projet assigné")) return;

        Utilisateur moi = mainFrame.getService().getUtilisateurConnecte();
        JiraService service = mainFrame.getService();

        for (Projet p : service.getProjets().values()) {
            
            // 1. VÉRIFICATION DE LA VISIBILITÉ DU PROJET (Sécurité)
            boolean estMonProjet = (p.getManager() != null && p.getManager().getId().equals(moi.getId()));
            boolean suisMembre = service.estMembreDuProjet(p.getId(), moi.getId());
            
            if (!estMonProjet && !suisMembre) {
                continue; // Je ne suis ni chef ni membre -> Je ne vois pas ce projet
            }

            // 2. FILTRE DE LA SÉLECTION (ComboBox)
            if (selection.equals("TOUS MES PROJETS") || selection.equals(p.getNom())) {
                
                for (Tache t : p.getBacklog()) {
                    // --- FILTRE DES TÂCHES (CONFIDENTIALITÉ DEV) ---
                    // Si je suis un simple Dev (pas le responsable du projet)
                    if (!estMonProjet) {
                        // Je ne vois pas les tâches assignées aux autres
                        if (t.getAssignee() != null && !t.getAssignee().getId().equals(moi.getId())) {
                            continue; 
                        }
                    }
                    // -----------------------------------------------

                    Object[] ligne = {
                        t.getId().substring(0, 8),
                        t.getTitre(),
                        t.getStatut(),
                        t.getPriorite(),
                        (t.getAssignee() != null ? t.getAssignee().getNomComplet() : "Non assigné")
                    };
                    tableModel.addRow(ligne);
                }
            }
        }
    }

    // --- ACTIONS ---

    private void supprimerTacheAction() {
        int row = tasksTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Sélectionnez une tâche."); return; }
        
        if (!estChefOuManager(mainFrame.getService().getUtilisateurConnecte())) {
            JOptionPane.showMessageDialog(this, "⛔ Seul le Chef de Projet peut supprimer des tâches.", "Accès Refusé", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String idVisuel = (String) tableModel.getValueAt(row, 0);
        String idComplet = trouverIdComplet(idVisuel);
        
        int confirm = JOptionPane.showConfirmDialog(this, "Supprimer cette tâche ?", "Confirmer", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            for (Projet p : mainFrame.getService().getProjets().values()) {
                p.getBacklog().removeIf(t -> t.getId().equals(idComplet));
            }
            chargerDonnees();
        }
    }

    private void changerStatutAction() {
        int row = tasksTable.getSelectedRow();
        if (row == -1) return;
        
        String idVisuel = (String) tableModel.getValueAt(row, 0);
        Tache laTache = trouverTacheParIdVisuel(idVisuel);
        if (laTache == null) return;

        Utilisateur moi = mainFrame.getService().getUtilisateurConnecte();
        boolean estChef = estChefOuManager(moi);

        if (laTache.getStatut() == Status.FERME && !estChef) {
             JOptionPane.showMessageDialog(this, "⛔ TÂCHE VERROUILLÉE (Validée par le Chef).", "Lecture Seule", JOptionPane.ERROR_MESSAGE);
             return;
        }

        if (!estChef && (laTache.getAssignee() == null || !laTache.getAssignee().getId().equals(moi.getId()))) {
            JOptionPane.showMessageDialog(this, "⛔ Vous ne pouvez modifier que vos tâches.", "Accès Refusé", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Status[] choix = estChef ? Status.values() : new Status[] { Status.A_FAIRE, Status.EN_COURS, Status.TERMINE };
        Status nouveau = (Status) JOptionPane.showInputDialog(this, "Statut :", "Workflow", JOptionPane.QUESTION_MESSAGE, null, choix, laTache.getStatut());
        
        if (nouveau != null) { 
            mainFrame.getService().changerStatutTache(laTache.getId(), nouveau);
            chargerDonnees(); 
        }
    }

    private void assignerMembreAction() {
        int row = tasksTable.getSelectedRow();
        if (row == -1) return;
        String idVisuel = (String) tableModel.getValueAt(row, 0);
        String idComplet = trouverIdComplet(idVisuel);
        
        List<Utilisateur> devs = mainFrame.getService().getDeveloppeursSeulement();
        if (devs.isEmpty()) return;

        Utilisateur[] choix = devs.toArray(new Utilisateur[0]);
        Utilisateur sel = (Utilisateur) JOptionPane.showInputDialog(this, "Assigner à :", "Assignation", JOptionPane.QUESTION_MESSAGE, null, choix, choix[0]);
        
        if (sel != null && idComplet != null) { 
            mainFrame.getService().assignerTacheGlobale(idComplet, sel); 
            chargerDonnees(); 
        }
    }

    // --- UTILS & ACTIONS CHEF (Code inchangé ou simplifié pour lisibilité) ---
    private void inviterMembreAction() {
        Projet p = recupererProjetSelectionne();
        if (p == null) return;
        List<Utilisateur> devs = mainFrame.getService().getDeveloppeursSeulement();
        Utilisateur sel = (Utilisateur) JOptionPane.showInputDialog(this, "Inviter :", "Ajout", JOptionPane.QUESTION_MESSAGE, null, devs.toArray(), devs.isEmpty()?null:devs.get(0));
        if (sel != null) { mainFrame.getService().ajouterMembreAuProjet(p.getId(), sel.getId()); JOptionPane.showMessageDialog(this, "Ajouté !"); }
    }

    private void retirerMembreAction() {
        Projet p = recupererProjetSelectionne();
        if (p == null) return;
        List<Utilisateur> m = mainFrame.getService().getMembresDuProjet(p.getId());
        Utilisateur sel = (Utilisateur) JOptionPane.showInputDialog(this, "Retirer :", "Retrait", JOptionPane.WARNING_MESSAGE, null, m.toArray(), m.isEmpty()?null:m.get(0));
        if (sel != null) { mainFrame.getService().retirerMembreDuProjet(p.getId(), sel.getId()); JOptionPane.showMessageDialog(this, "Retiré !"); }
    }

    private void supprimerProjetAction() {
        Projet p = recupererProjetSelectionne();
        if (p != null && JOptionPane.showConfirmDialog(this, "Supprimer ?", "Confirmer", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            mainFrame.getService().supprimerProjet(p.getId());
            chargerDonnees();
        }
    }

    private Projet recupererProjetSelectionne() {
        String nom = (String) projectSelector.getSelectedItem();
        if (nom == null || nom.equals("TOUS LES PROJETS") || nom.equals("Aucun projet assigné")) { JOptionPane.showMessageDialog(this, "Sélectionnez un projet."); return null; }
        for (Projet p : mainFrame.getService().getProjets().values()) if (p.getNom().equals(nom)) return p;
        return null;
    }

    private String trouverIdComplet(String idVisuel) {
        Tache t = trouverTacheParIdVisuel(idVisuel);
        return (t != null) ? t.getId() : null;
    }

    private Tache trouverTacheParIdVisuel(String idVisuel) {
        for (Projet p : mainFrame.getService().getProjets().values()) for (Tache t : p.getBacklog()) if (t.getId().startsWith(idVisuel)) return t;
        return null;
    }
}