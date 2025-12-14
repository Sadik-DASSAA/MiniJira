package views;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

import com.jira.enums.Priorite;
import com.jira.enums.TypeBug;
import models.Projet;
import models.Utilisateur;
import service.JiraService;

public class TicketFormDialog extends JDialog {

    private MainFrame mainFrame;
    private JComboBox<String> projetCombo;
    private JTextField titreField;
    private JTextArea descField;
    private JComboBox<Priorite> prioriteCombo;
    private JComboBox<TypeBug> typeCombo;

    public TicketFormDialog(MainFrame frame) {
        super(frame, "Nouveau Ticket (Bug)", true);
        this.mainFrame = frame;
        this.setSize(450, 500);
        this.setLocationRelativeTo(frame);
        this.setLayout(new GridLayout(6, 2, 10, 10));

        // 1. SÉLECTEUR DE PROJET (FILTRÉ)
        add(new JLabel("  Projet concerné :"));
        projetCombo = new JComboBox<>();
        remplirProjetsFiltres(); // <--- C'est ici que la magie opère
        add(projetCombo);

        // 2. Titre
        add(new JLabel("  Titre du Bug :"));
        titreField = new JTextField();
        add(titreField);

        // 3. Description
        add(new JLabel("  Description :"));
        descField = new JTextArea();
        descField.setLineWrap(true);
        add(new JScrollPane(descField));

        // 4. Priorité
        add(new JLabel("  Priorité :"));
        prioriteCombo = new JComboBox<>(Priorite.values());
        add(prioriteCombo);
        
        // 5. Type
        add(new JLabel("  Type de Bug :"));
        typeCombo = new JComboBox<>(TypeBug.values());
        add(typeCombo);

        // 6. Boutons
        JButton cancelBtn = new JButton("Annuler");
        cancelBtn.addActionListener(e -> dispose());
        add(cancelBtn);

        JButton saveBtn = new JButton("Sauvegarder");
        saveBtn.setBackground(new Color(0, 128, 0));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.addActionListener(e -> sauvegarderTicket());
        add(saveBtn);
    }

    /**
     * Remplit la liste des projets en respectant les droits d'accès.
     * On ne voit que SES projets ou les projets où on est INVITÉ.
     */
    private void remplirProjetsFiltres() {
        JiraService service = mainFrame.getService();
        Utilisateur moi = service.getUtilisateurConnecte();
        
        projetCombo.removeAllItems();

        for (Projet p : service.getProjets().values()) {
            boolean visible = false;

            // RÈGLE 1 : Je suis le Chef/Manager de ce projet
            if (p.getManager() != null && p.getManager().getId().equals(moi.getId())) {
                visible = true;
            }
            // RÈGLE 2 : Je suis membre invité dans ce projet
            else if (service.estMembreDuProjet(p.getId(), moi.getId())) {
                visible = true;
            }

            // On ajoute seulement si on a le droit
            if (visible) {
                projetCombo.addItem(p.getNom());
            }
        }
    }

    private void sauvegarderTicket() {
        String nomProjet = (String) projetCombo.getSelectedItem();
        String titre = titreField.getText().trim();
        String desc = descField.getText().trim();
        Priorite prio = (Priorite) prioriteCombo.getSelectedItem();
        TypeBug type = (TypeBug) typeCombo.getSelectedItem();

        if (nomProjet == null || titre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le projet et le titre sont obligatoires !");
            return;
        }

        // Retrouver l'ID du projet à partir du nom
        JiraService service = mainFrame.getService();
        String idProjet = null;
        for (Projet p : service.getProjets().values()) {
            if (p.getNom().equals(nomProjet)) {
                idProjet = p.getId();
                break;
            }
        }

        if (idProjet != null) {
            service.creerBug(idProjet, titre, desc, prio, "v1.0", type);
            JOptionPane.showMessageDialog(this, "Ticket créé avec succès !");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Erreur : Projet introuvable.");
        }
    }
}