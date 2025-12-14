package views;

import javax.swing.*;
import java.awt.*;
import java.util.UUID;
import models.Developpeur;
import models.Utilisateur;

public class UserFormDialog extends JDialog {

    private JTextField nomField, prenomField, emailField;
    private JComboBox<String> roleCombo;
    private Utilisateur utilisateurAModifier = null; // Stocke l'user si on est en mode édition

    // Constructeur 1 : Création (Vide)
    public UserFormDialog(MainFrame frame) {
        this(frame, null); // Appelle l'autre constructeur avec null
    }

    // Constructeur 2 : Édition (Avec un utilisateur)
    public UserFormDialog(MainFrame frame, Utilisateur u) {
        super(frame, (u == null ? "Nouvel Utilisateur" : "Modifier Utilisateur"), true);
        this.utilisateurAModifier = u;
        
        this.setSize(400, 350);
        this.setLocationRelativeTo(frame);
        this.setLayout(new BorderLayout());

        JLabel title = new JLabel((u == null ? "Création de compte" : "Modification de compte"), SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        this.add(title, BorderLayout.NORTH);

        // --- FORMULAIRE ---
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10)); // 4 lignes seulement (pas de mdp en modif ici)
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        formPanel.add(new JLabel("Nom :"));
        nomField = new JTextField();
        formPanel.add(nomField);

        formPanel.add(new JLabel("Prénom :"));
        prenomField = new JTextField();
        formPanel.add(prenomField);

        formPanel.add(new JLabel("Email PRO :"));
        emailField = new JTextField();
        formPanel.add(emailField);

        // On cache le mot de passe en mode modification pour simplifier (ou on le laisse optionnel)
        // Ici je le retire pour éviter d'écraser le mot de passe par erreur.
        
        formPanel.add(new JLabel("Rôle / Spécialité :"));
        String[] roles = {"Developpeur", "Java Dev", "Angular Dev", "Chef", "Manager"};
        roleCombo = new JComboBox<>(roles);
        formPanel.add(roleCombo);

        // --- REMPLISSAGE SI ÉDITION ---
        if (utilisateurAModifier != null) {
            nomField.setText(utilisateurAModifier.getNom());
            prenomField.setText(utilisateurAModifier.getPrenom());
            emailField.setText(utilisateurAModifier.getEmail());
            
            if (utilisateurAModifier instanceof Developpeur) {
                roleCombo.setSelectedItem(((Developpeur) utilisateurAModifier).getSpecialite());
            }
        }

        this.add(formPanel, BorderLayout.CENTER);

        // --- BOUTONS ---
        JPanel btnPanel = new JPanel();
        JButton btnSave = new JButton(u == null ? "Créer" : "Sauvegarder");
        btnSave.setBackground(new Color(0, 102, 204));
        btnSave.setForeground(Color.WHITE);
        
        btnSave.addActionListener(e -> validerAction(frame));

        JButton btnCancel = new JButton("Annuler");
        btnCancel.addActionListener(e -> dispose());

        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);
        this.add(btnPanel, BorderLayout.SOUTH);
    }

    private void validerAction(MainFrame frame) {
        String nom = nomField.getText().trim();
        String prenom = prenomField.getText().trim();
        String email = emailField.getText().trim();
        String roleChoisi = (String) roleCombo.getSelectedItem();

        if (nom.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir les champs obligatoires.");
            return;
        }

        if (utilisateurAModifier == null) {
            // MODE CRÉATION
            Utilisateur nouveau = new Developpeur(nom, prenom, email, roleChoisi);
            nouveau.setMotDePasse("1234"); // Mdp par défaut
            nouveau.setId(UUID.randomUUID().toString());
            frame.getService().inscrireUtilisateur(nouveau);
            JOptionPane.showMessageDialog(this, "Utilisateur créé !");
        } else {
            // MODE MODIFICATION
            utilisateurAModifier.setNom(nom);
            utilisateurAModifier.setPrenom(prenom);
            utilisateurAModifier.setEmail(email);
            if (utilisateurAModifier instanceof Developpeur) {
                ((Developpeur) utilisateurAModifier).setSpecialite(roleChoisi);
            }
            // Appel au service pour update SQL
            frame.getService().modifierUtilisateurComplet(utilisateurAModifier);
            JOptionPane.showMessageDialog(this, "Modifications enregistrées !");
        }
        dispose();
    }
}