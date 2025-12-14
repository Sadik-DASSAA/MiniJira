package views;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import service.JiraService;

public class AdminPanelDialog extends JDialog {

    public AdminPanelDialog(MainFrame frame) {
        super(frame, "Administration Système (Super Admin)", true);
        this.setSize(600, 500);
        this.setLocationRelativeTo(frame);
        this.setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();

        // ONGLET 1 : LOGS D'AUDIT
        JPanel logsPanel = new JPanel(new BorderLayout());
        JTextArea logsArea = new JTextArea();
        logsArea.setEditable(false);
        logsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logsArea.setBackground(new Color(30, 30, 30));
        logsArea.setForeground(Color.GREEN); // Style "Matrix" / Console
        
        // Chargement des logs
        JiraService service = frame.getService();
        List<String> logs = service.getLogsAudit();
        StringBuilder sb = new StringBuilder();
        for (String log : logs) sb.append(log).append("\n");
        logsArea.setText(sb.toString());
        
        logsPanel.add(new JScrollPane(logsArea), BorderLayout.CENTER);
        tabs.addTab("🛡️ Logs de Sécurité", logsPanel);

        // ONGLET 2 : CONFIGURATION GLOBALE
        JPanel configPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        configPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        
        configPanel.add(new JLabel("Configuration des Workflows (Par défaut) :"));
        JComboBox<String> workflowCombo = new JComboBox<>(new String[]{"Standard (To Do -> Done)", "Agile (Scrum)", "Kanban Strict"});
        configPanel.add(workflowCombo);
        
        JCheckBox maintenanceCheck = new JCheckBox("Mode Maintenance (Bloquer accès utilisateurs)");
        configPanel.add(maintenanceCheck);
        
        JButton saveConfig = new JButton("Sauvegarder Paramètres");
        saveConfig.addActionListener(e -> JOptionPane.showMessageDialog(this, "Paramètres globaux mis à jour !"));
        configPanel.add(saveConfig);
        
        tabs.addTab("⚙️ Paramètres Globaux", configPanel);

        this.add(tabs, BorderLayout.CENTER);
    }
}