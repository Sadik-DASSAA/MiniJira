package views;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import com.jira.db.DatabaseConnection;
import models.Utilisateur;

public class CommentsDialog extends JDialog {
    private MainFrame mainFrame;
    private String idTache;
    private JTextArea chatArea;
    private JTextField inputField;

    public CommentsDialog(MainFrame frame, String idTache) {
        super(frame, "Discussion / Commentaires", true);
        this.mainFrame = frame;
        this.idTache = idTache;
        this.setSize(400, 500);
        this.setLocationRelativeTo(frame);
        
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setBackground(new Color(230, 230, 250));
        chargerCommentaires(); // C'est ici que la magie opère (lecture BDD)

        inputField = new JTextField();
        JButton btnSend = new JButton("Envoyer");
        btnSend.addActionListener(e -> envoyerMessage());

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(inputField, BorderLayout.CENTER);
        bottom.add(btnSend, BorderLayout.EAST);

        this.add(new JScrollPane(chatArea), BorderLayout.CENTER);
        this.add(bottom, BorderLayout.SOUTH);
    }

    private void chargerCommentaires() {
        chatArea.setText("");
        String sql = "SELECT * FROM commentaires WHERE tache_id = ? ORDER BY date_creation ASC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, idTache);
            ResultSet rs = pst.executeQuery();
            while(rs.next()) {
                String auteur = rs.getString("auteur");
                String msg = rs.getString("message");
                chatArea.append("[" + auteur + "] : " + msg + "\n");
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void envoyerMessage() {
        String msg = inputField.getText().trim();
        if(msg.isEmpty()) return;
        Utilisateur moi = mainFrame.getService().getUtilisateurConnecte();
        mainFrame.getService().ajouterCommentaireBDD(idTache, moi.getNom(), msg);
        inputField.setText("");
        chargerCommentaires(); // Rafraichissement immédiat
    }
}