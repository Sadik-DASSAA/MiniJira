package views;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import models.Projet;
import models.Tache;

public class SprintDialog extends JDialog {

    private JTextField nameField;
    private JTextField dateDebutField;
    private JTextField dateFinField;
    private JComboBox<String> taskSelector; // Sélecteur de tâche

    public SprintDialog(MainFrame frame, String idProjet) {
        super(frame, "Nouveau Sprint", true);
        this.setSize(450, 350);
        this.setLocationRelativeTo(frame);
        this.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10)); // 5 lignes
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. SÉLECTEUR DE TÂCHE (Pour nommer le sprint)
        formPanel.add(new JLabel("Basé sur la tâche :"));
        taskSelector = new JComboBox<>();
        taskSelector.addItem("-- Sélectionner une tâche --");
        
        // On remplit la liste avec les tâches du projet
        Projet projet = frame.getService().getProjets().get(idProjet);
        if (projet != null) {
            for (Tache t : projet.getBacklog()) {
                taskSelector.addItem(t.getTitre());
            }
        }
        formPanel.add(taskSelector);

        // 2. NOM DU SPRINT (Automatique ou Manuel)
        formPanel.add(new JLabel("Nom du Sprint :"));
        nameField = new JTextField();
        formPanel.add(nameField);

        // LOGIQUE MAGIQUE : Quand on choisit une tâche, le nom se remplit seul
        taskSelector.addActionListener(e -> {
            String selected = (String) taskSelector.getSelectedItem();
            if (selected != null && !selected.startsWith("--")) {
                nameField.setText(selected); // Le nom du sprint devient le titre de la tâche
            }
        });

        // 3. DATES
        formPanel.add(new JLabel("Date Début (YYYY-MM-DD) :"));
        dateDebutField = new JTextField(LocalDate.now().toString());
        formPanel.add(dateDebutField);

        formPanel.add(new JLabel("Date Fin (YYYY-MM-DD) :"));
        dateFinField = new JTextField(LocalDate.now().plusWeeks(2).toString()); // Par défaut +2 semaines
        formPanel.add(dateFinField);

        this.add(formPanel, BorderLayout.CENTER);

        // 4. BOUTONS
        JPanel btnPanel = new JPanel();
        JButton btnSave = new JButton("Créer le Sprint");
        btnSave.setBackground(new Color(60, 179, 113));
        btnSave.setForeground(Color.WHITE);
        
        btnSave.addActionListener(e -> {
            String nom = nameField.getText();
            String deb = dateDebutField.getText();
            String fin = dateFinField.getText();

            if (nom.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Le nom du sprint est obligatoire.");
                return;
            }

            frame.getService().creerSprint(idProjet, nom, deb, fin);
            JOptionPane.showMessageDialog(this, "Sprint '" + nom + "' créé avec succès !");
            dispose();
        });

        JButton btnCancel = new JButton("Annuler");
        btnCancel.addActionListener(e -> dispose());

        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);
        this.add(btnPanel, BorderLayout.SOUTH);
    }
}