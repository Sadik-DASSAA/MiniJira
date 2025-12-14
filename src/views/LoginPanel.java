package views;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import models.Utilisateur;

public class LoginPanel extends JPanel {

    private MainFrame mainFrame;
    private JTextField emailField;
    private JPasswordField passField;
    
    // Le domaine par défaut
    private final String DOMAINE_DEFAUT = "@minijira.ma";

    public LoginPanel(MainFrame frame) {
        this.mainFrame = frame;
        this.setLayout(new GridBagLayout());
        this.setBackground(new Color(240, 248, 255)); // Fond bleu très clair

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- TITRE ---
        JLabel titleLabel = new JLabel("CONNEXION MINI-JIRA");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(44, 62, 80));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        this.add(titleLabel, gbc);

        // --- CHAMP NOM D'UTILISATEUR (EMAIL) ---
        gbc.gridy++; 
        gbc.gridwidth = 2;
        JLabel lblEmail = new JLabel("Nom d'utilisateur :");
        lblEmail.setFont(new Font("Arial", Font.PLAIN, 14));
        this.add(lblEmail, gbc);
        
        gbc.gridy++;
        // Création d'un panneau composite pour coller le champ et le domaine
        JPanel emailPanel = new JPanel(new BorderLayout());
        emailPanel.setBackground(Color.WHITE);
        emailPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY)); // Bordure autour du tout
        
        emailField = new JTextField(15);
        emailField.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5)); // Pas de bordure interne
        emailField.setFont(new Font("Arial", Font.PLAIN, 14));
        
        JLabel domainLabel = new JLabel(DOMAINE_DEFAUT + "  ");
        domainLabel.setFont(new Font("Arial", Font.BOLD, 14));
        domainLabel.setForeground(Color.GRAY);
        domainLabel.setBackground(Color.WHITE);
        domainLabel.setOpaque(true);

        emailPanel.add(emailField, BorderLayout.CENTER);
        emailPanel.add(domainLabel, BorderLayout.EAST);
        
        // On ajoute ce panneau composite au formulaire
        emailPanel.setPreferredSize(new Dimension(300, 35));
        this.add(emailPanel, gbc);

        // --- CHAMP MOT DE PASSE ---
        gbc.gridy++;
        JLabel lblPass = new JLabel("Mot de passe :");
        lblPass.setFont(new Font("Arial", Font.PLAIN, 14));
        this.add(lblPass, gbc);
        
        gbc.gridy++;
        passField = new JPasswordField(20);
        passField.setPreferredSize(new Dimension(300, 35));
        passField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode() == KeyEvent.VK_ENTER) loginAction();
            }
        });
        this.add(passField, gbc);

        // --- BOUTON CONNEXION ---
        gbc.gridy++;
        gbc.insets = new Insets(20, 10, 10, 10);
        JButton loginBtn = new JButton("Se connecter");
        loginBtn.setBackground(new Color(0, 102, 204));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("Arial", Font.BOLD, 14));
        loginBtn.setFocusPainted(false);
        loginBtn.setPreferredSize(new Dimension(300, 45));
        loginBtn.addActionListener(e -> loginAction());
        this.add(loginBtn, gbc);
    }

    private void loginAction() {
        String inputUser = emailField.getText().trim();
        String pass = new String(passField.getPassword());

        if (inputUser.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs.", "Erreur", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // --- LOGIQUE INTELLIGENTE ---
        // Si l'utilisateur n'a pas tapé "@", on ajoute le domaine par défaut
        String emailComplet;
        if (!inputUser.contains("@")) {
            emailComplet = inputUser + DOMAINE_DEFAUT;
        } else {
            emailComplet = inputUser; // Il a peut-être tapé son email perso complet
        }

        Utilisateur user = mainFrame.getService().seConnecter(emailComplet, pass);

        if (user != null) {
            mainFrame.afficherEcran("DASHBOARD");
        } else {
            JOptionPane.showMessageDialog(this, 
                "Échec de connexion pour : " + emailComplet + "\nVérifiez vos identifiants.", 
                "Accès Refusé", JOptionPane.ERROR_MESSAGE);
        }
    }
}