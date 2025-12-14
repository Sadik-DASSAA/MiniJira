package views;

import javax.swing.*;
import java.awt.*;
import models.Sprint;

public class SprintEditDialog extends JDialog {

    private JTextField nomField;
    private JTextField dateDebutField;
    private JTextField dateFinField;

    public SprintEditDialog(MainFrame frame, String idSprint) {
        super(frame, "Modifier le Sprint (Délai)", true);
        this.setSize(400, 300);
        this.setLocationRelativeTo(frame);
        this.setLayout(new BorderLayout());

        // Récupération des données actuelles
        Sprint s = frame.getService().getSprintById(idSprint);
        if (s == null) { dispose(); return; }

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        form.add(new JLabel("Nom du Sprint :"));
        nomField = new JTextField(s.getNom());
        form.add(nomField);

        form.add(new JLabel("Date Début (YYYY-MM-DD) :"));
        dateDebutField = new JTextField(s.getDateDebut().toString());
        form.add(dateDebutField);

        form.add(new JLabel("Date Fin (YYYY-MM-DD) :"));
        dateFinField = new JTextField(s.getDateFin().toString());
        // On met la date de fin en gras car c'est ça qu'on veut modifier
        dateFinField.setFont(new Font("Arial", Font.BOLD, 14)); 
        dateFinField.setForeground(new Color(0, 102, 204));
        form.add(dateFinField);

        form.add(new JLabel("")); // Vide pour alignement
        form.add(new JLabel("<html><small>Modifiez la date de fin pour<br>augmenter le délai.</small></html>"));

        this.add(form, BorderLayout.CENTER);

        // Boutons
        JPanel btnPanel = new JPanel();
        JButton btnSave = new JButton("Enregistrer modifications");
        btnSave.setBackground(new Color(255, 140, 0)); // Orange
        btnSave.setForeground(Color.WHITE);
        
        btnSave.addActionListener(e -> {
            frame.getService().updateSprint(
                idSprint, 
                nomField.getText(), 
                dateDebutField.getText(), 
                dateFinField.getText()
            );
            JOptionPane.showMessageDialog(this, "Sprint mis à jour !");
            dispose();
        });

        JButton btnCancel = new JButton("Annuler");
        btnCancel.addActionListener(e -> dispose());

        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);
        this.add(btnPanel, BorderLayout.SOUTH);
    }
}