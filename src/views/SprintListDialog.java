package views;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import models.Sprint;
import models.Projet;
import models.Utilisateur;

public class SprintListDialog extends JDialog {

    private MainFrame mainFrame;
    private String idProjet;
    private JTable table;
    private DefaultTableModel model;

    public SprintListDialog(MainFrame frame, String idProjet) {
        super(frame, "Calendrier des Sprints", true);
        this.mainFrame = frame;
        this.idProjet = idProjet;
        
        this.setSize(750, 450);
        this.setLocationRelativeTo(frame);
        this.setLayout(new BorderLayout());

        // EN-TÊTE
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(245, 245, 245));
        JLabel lblTitre = new JLabel("Gestion des Délais & Sprints");
        lblTitre.setFont(new Font("Arial", Font.BOLD, 18));
        headerPanel.add(lblTitre);
        this.add(headerPanel, BorderLayout.NORTH);

        // TABLEAU
        String[] colonnes = {"ID", "Nom du Sprint", "Date Début", "Date Fin", "Statut"};
        
        model = new DefaultTableModel(colonnes, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(30);
        rafraichirTable();

        // Renderer pour les couleurs (Statut)
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String val = (String) value;
                setFont(new Font("Arial", Font.BOLD, 12));
                setHorizontalAlignment(SwingConstants.CENTER);
                if ("PASSÉ".equals(val)) setForeground(Color.RED);
                else if ("EN COURS".equals(val)) setForeground(new Color(0, 153, 0));
                else if ("EN ATTENTE".equals(val)) setForeground(Color.ORANGE);
                else setForeground(Color.BLACK);
                return c;
            }
        });

        this.add(new JScrollPane(table), BorderLayout.CENTER);

        // BOUTONS (Bas de page)
        JPanel btnPanel = new JPanel();
        
        // --- LOGIQUE DE SÉCURITÉ ---
        // On vérifie si l'utilisateur connecté est le Manager de ce projet
        Utilisateur moi = frame.getService().getUtilisateurConnecte();
        Projet p = frame.getService().getProjets().get(idProjet);
        
        boolean estLeChef = false;
        if (p != null && p.getManager() != null) {
            if (p.getManager().getId().equals(moi.getId())) {
                estLeChef = true;
            }
        }
        
        // Le bouton n'est ajouté QUE si c'est le chef
        if (estLeChef) {
            JButton btnEdit = new JButton("✏️ Modifier / Augmenter Délai");
            btnEdit.setBackground(new Color(255, 140, 0)); // Orange
            btnEdit.setForeground(Color.WHITE);
            btnEdit.addActionListener(e -> actionModifier());
            btnPanel.add(btnEdit);
        }
        // ---------------------------

        JButton btnFermer = new JButton("Fermer");
        btnFermer.addActionListener(e -> dispose());
        
        btnPanel.add(btnFermer);
        this.add(btnPanel, BorderLayout.SOUTH);
    }

    private void rafraichirTable() {
        model.setRowCount(0);
        List<Sprint> sprints = mainFrame.getService().getSprintsDuProjet(idProjet);
        LocalDate aujourdhui = LocalDate.now();

        for (Sprint s : sprints) {
            String statut;
            if (s.getDateFin().isBefore(aujourdhui)) statut = "PASSÉ";
            else if (s.getDateDebut().isAfter(aujourdhui)) statut = "EN ATTENTE";
            else statut = "EN COURS";

            model.addRow(new Object[]{
                s.getId(), 
                s.getNom(),
                s.getDateDebut().toString(),
                s.getDateFin().toString(),
                statut
            });
        }
    }

    private void actionModifier() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un sprint à modifier.");
            return;
        }
        String idSprint = (String) model.getValueAt(row, 0);
        new SprintEditDialog(mainFrame, idSprint).setVisible(true);
        rafraichirTable();
    }
}