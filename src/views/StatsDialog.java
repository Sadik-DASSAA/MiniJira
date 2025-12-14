package views;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import models.Projet;
import models.Tache;
import models.Utilisateur;
import com.jira.enums.Status;

public class StatsDialog extends JDialog {

    private MainFrame mainFrame;
    private JComboBox<String> projectCombo;
    
    // Composants graphiques à mettre à jour
    private JProgressBar globalProgress;
    private JLabel lblTotal, lblTodo, lblInProgress, lblDone;
    private JPanel devStatsPanel; // Panneau dynamique pour les devs

    public StatsDialog(MainFrame frame) {
        super(frame, "Tableau de Bord & Statistiques", true);
        this.mainFrame = frame;
        this.setSize(600, 500);
        this.setLocationRelativeTo(frame);
        this.setLayout(new BorderLayout());

        // --- 1. BARRE DE SÉLECTION DU PROJET ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(new Color(240, 248, 255));
        topPanel.add(new JLabel("Analyser le projet : "));
        
        projectCombo = new JComboBox<>();
        chargerProjetsDuManager();
        projectCombo.addActionListener(e -> calculerStatistiques());
        topPanel.add(projectCombo);
        
        this.add(topPanel, BorderLayout.NORTH);

        // --- 2. CONTENU PRINCIPAL (Grille) ---
        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // A. GLOBAL STATUS (Haut)
        JPanel globalPanel = new JPanel(new BorderLayout());
        globalPanel.setBorder(creerBordure("Avancement Global"));
        
        // Barre de progression
        globalProgress = new JProgressBar(0, 100);
        globalProgress.setStringPainted(true);
        globalProgress.setFont(new Font("Arial", Font.BOLD, 16));
        globalProgress.setForeground(new Color(60, 179, 113)); // Vert
        globalProgress.setPreferredSize(new Dimension(100, 40));
        globalPanel.add(globalProgress, BorderLayout.NORTH);

        // Détails chiffrés
        JPanel numbersPanel = new JPanel(new GridLayout(1, 4));
        lblTotal = creerLabelStat("TOTAL", Color.BLACK);
        lblTodo = creerLabelStat("À FAIRE", Color.RED);
        lblInProgress = creerLabelStat("EN COURS", Color.ORANGE);
        lblDone = creerLabelStat("TERMINÉ", new Color(0, 100, 0)); // Vert foncé
        
        numbersPanel.add(lblTotal);
        numbersPanel.add(lblTodo);
        numbersPanel.add(lblInProgress);
        numbersPanel.add(lblDone);
        globalPanel.add(numbersPanel, BorderLayout.CENTER);

        centerPanel.add(globalPanel);

        // B. CHARGE DE TRAVAIL (Bas)
        // On met ça dans un JScrollPane car il peut y avoir beaucoup de devs
        devStatsPanel = new JPanel();
        devStatsPanel.setLayout(new BoxLayout(devStatsPanel, BoxLayout.Y_AXIS));
        
        JScrollPane scrollDev = new JScrollPane(devStatsPanel);
        scrollDev.setBorder(creerBordure("Charge de travail par Développeur"));
        centerPanel.add(scrollDev);

        this.add(centerPanel, BorderLayout.CENTER);

        // --- 3. PIED DE PAGE ---
        JButton btnClose = new JButton("Fermer");
        btnClose.addActionListener(e -> dispose());
        JPanel bottom = new JPanel();
        bottom.add(btnClose);
        this.add(bottom, BorderLayout.SOUTH);

        // Calcul initial
        calculerStatistiques();
    }

    // --- LOGIQUE MÉTIER ---

    private void chargerProjetsDuManager() {
        Utilisateur moi = mainFrame.getService().getUtilisateurConnecte();
        for (Projet p : mainFrame.getService().getProjets().values()) {
            // On affiche seulement les projets où je suis Manager (ou tout si Admin)
            if (p.getManager() != null && p.getManager().getId().equals(moi.getId())) {
                projectCombo.addItem(p.getNom());
            }
        }
    }

    private void calculerStatistiques() {
        String nomProjet = (String) projectCombo.getSelectedItem();
        if (nomProjet == null) return;

        // 1. Trouver le projet
        Projet projet = null;
        for (Projet p : mainFrame.getService().getProjets().values()) {
            if (p.getNom().equals(nomProjet)) { projet = p; break; }
        }
        if (projet == null) return;

        // 2. Compter les tâches
        int total = projet.getBacklog().size();
        int todo = 0;
        int inProgress = 0;
        int done = 0;

        // Map pour compter les tâches par développeur
        Map<String, Integer> tasksPerDev = new HashMap<>();

        for (Tache t : projet.getBacklog()) {
            if (t.getStatut() == Status.A_FAIRE) todo++;
            else if (t.getStatut() == Status.EN_COURS) inProgress++;
            else if (t.getStatut() == Status.TERMINE) done++;

            // Compter pour le dev
            if (t.getAssignee() != null) {
                String devName = t.getAssignee().getNomComplet();
                tasksPerDev.put(devName, tasksPerDev.getOrDefault(devName, 0) + 1);
            } else {
                tasksPerDev.put("Non assigné", tasksPerDev.getOrDefault("Non assigné", 0) + 1);
            }
        }

        // 3. Mettre à jour l'interface
        lblTotal.setText("<html><center>TOTAL<br><h1>" + total + "</h1></center></html>");
        lblTodo.setText("<html><center>À FAIRE<br><h1>" + todo + "</h1></center></html>");
        lblInProgress.setText("<html><center>EN COURS<br><h1>" + inProgress + "</h1></center></html>");
        lblDone.setText("<html><center>TERMINÉ<br><h1>" + done + "</h1></center></html>");

        // Barre de progression
        int pourcentage = (total == 0) ? 0 : (int) ((done / (double) total) * 100);
        globalProgress.setValue(pourcentage);
        
        // Couleur dynamique de la barre
        if (pourcentage < 30) globalProgress.setForeground(Color.RED);
        else if (pourcentage < 70) globalProgress.setForeground(Color.ORANGE);
        else globalProgress.setForeground(new Color(60, 179, 113));

        // 4. Liste des développeurs (Nettoyage et remplissage)
        devStatsPanel.removeAll();
        for (Map.Entry<String, Integer> entry : tasksPerDev.entrySet()) {
            JPanel p = new JPanel(new BorderLayout());
            p.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            p.add(new JLabel(entry.getKey()), BorderLayout.WEST);
            
            // Une petite barre pour chaque dev
            JProgressBar pb = new JProgressBar(0, total); // Max = nb total de tâches
            pb.setValue(entry.getValue());
            pb.setString(entry.getValue() + " tâches");
            pb.setStringPainted(true);
            p.add(pb, BorderLayout.CENTER);
            
            devStatsPanel.add(p);
        }
        devStatsPanel.revalidate();
        devStatsPanel.repaint();
    }

    // --- UTILITAIRES GRAPHIQUES ---

    private JLabel creerLabelStat(String titre, Color couleur) {
        JLabel l = new JLabel("<html><center>" + titre + "<br><h1>0</h1></center></html>", SwingConstants.CENTER);
        l.setForeground(couleur);
        l.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.LIGHT_GRAY));
        return l;
    }

    private TitledBorder creerBordure(String titre) {
        TitledBorder border = BorderFactory.createTitledBorder(titre);
        border.setTitleFont(new Font("Arial", Font.BOLD, 14));
        border.setTitleColor(new Color(0, 102, 204));
        return border;
    }
}