package views;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.List;
import models.PieceJointe;

public class AttachmentsDialog extends JDialog {
    private MainFrame mainFrame;
    private String idTache;
    private DefaultListModel<String> listModel;

    public AttachmentsDialog(MainFrame frame, String idTache) {
        super(frame, "Pièces Jointes", true);
        this.mainFrame = frame;
        this.idTache = idTache;
        this.setSize(400, 300);
        this.setLocationRelativeTo(frame);

        listModel = new DefaultListModel<>();
        JList<String> fileList = new JList<>(listModel);
        chargerFichiers();

        JButton btnAdd = new JButton("Ajouter un fichier");
        btnAdd.addActionListener(e -> ajouterFichierAction());

        JButton btnOpen = new JButton("Ouvrir / Voir");
        btnOpen.addActionListener(e -> {
            String selection = fileList.getSelectedValue();
            if(selection != null) JOptionPane.showMessageDialog(this, "Fichier stocké dans : uploads/" + selection);
        });

        JPanel bottom = new JPanel();
        bottom.add(btnAdd);
        bottom.add(btnOpen);

        this.add(new JScrollPane(fileList), BorderLayout.CENTER);
        this.add(bottom, BorderLayout.SOUTH);
    }

    private void chargerFichiers() {
        listModel.clear();
        List<PieceJointe> pieces = mainFrame.getService().getPiecesJointes(idTache);
        for(PieceJointe pj : pieces) {
            listModel.addElement(pj.getNomFichier());
        }
    }

    private void ajouterFichierAction() {
        JFileChooser chooser = new JFileChooser();
        if(chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            mainFrame.getService().ajouterPieceJointe(idTache, f);
            chargerFichiers();
        }
    }
}