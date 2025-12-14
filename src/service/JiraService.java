package service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import com.jira.db.DatabaseConnection;
import com.jira.enums.Priorite;
import com.jira.enums.Status;
import com.jira.enums.TypeBug;

import models.Bug;
import models.Developpeur;
import models.Projet;
import models.Sprint;
import models.Tache;
import models.Utilisateur;
import models.Commentaire;
import models.PieceJointe;

/**
 * Service Principal (Contrôleur).
 * Version : FINALE ET NETTOYÉE
 */
public class JiraService {

    private Map<String, Projet> projets;
    private List<Utilisateur> utilisateurs;
    private Utilisateur utilisateurConnecte;

    public JiraService() {
        this.projets = new HashMap<>();
        this.utilisateurs = new ArrayList<>();
        
        System.out.println("Chargement des données...");
        chargerUtilisateursDepuisBDD();
        chargerProjetsDepuisBDD();
    }

    // =========================================================================
    // 1. GESTION DES UTILISATEURS
    // =========================================================================

    public void inscrireUtilisateur(Utilisateur u) {
        String sql = "INSERT INTO utilisateurs (id, nom, prenom, email, password, role, specialite) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            
            pst.setString(1, u.getId());
            pst.setString(2, u.getNom());
            pst.setString(3, u.getPrenom());
            pst.setString(4, u.getEmail());
            pst.setString(5, u.getMotDePasse());
            
            if (u instanceof Developpeur) {
                pst.setString(6, "Developpeur");
                pst.setString(7, ((Developpeur) u).getSpecialite());
            } else {
                pst.setString(6, "Manager");
                pst.setString(7, "Chef");
            }
            pst.executeUpdate();
            this.utilisateurs.add(u);
            System.out.println("✅ Utilisateur inscrit : " + u.getNom());
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public Utilisateur seConnecter(String email, String password) {
        String sql = "SELECT * FROM utilisateurs WHERE email = ? AND password = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
             
            pst.setString(1, email);
            pst.setString(2, password);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                boolean estActif = rs.getBoolean("actif");
                if (!estActif) {
                    System.out.println("⛔ Compte désactivé : " + email);
                    return null;
                }

                Utilisateur user = mapResultSetToUser(rs);
                this.utilisateurConnecte = user;
                
                logAction("Connexion", "L'utilisateur " + user.getNom() + " s'est connecté.");
                return user;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // --- ADMIN METHODS ---

    public void updateUserStatus(String id, boolean actif) {
        modifierStatutUtilisateur(id, actif);
    }

    public void modifierStatutUtilisateur(String idUser, boolean actif) {
        String sql = "UPDATE utilisateurs SET actif = ? WHERE id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setBoolean(1, actif);
            pst.setString(2, idUser);
            pst.executeUpdate();
            
            Utilisateur u = getUtilisateurParId(idUser);
            if(u != null) u.setActif(actif);

            logAction("Administration", "Utilisateur " + idUser + (actif ? " réactivé" : " désactivé"));
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void updateUserRole(String id, String newRole) {
        changerRoleUtilisateur(id, newRole);
    }

    public void changerRoleUtilisateur(String id, String nouveauRole) {
        String sql = "UPDATE utilisateurs SET specialite = ? WHERE id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            
            pst.setString(1, nouveauRole);
            pst.setString(2, id);
            pst.executeUpdate();
            
            Utilisateur u = getUtilisateurParId(id);
            if (u instanceof Developpeur) {
                ((Developpeur) u).setSpecialite(nouveauRole);
            }
            logAction("Administration", "Utilisateur " + id + " promu : " + nouveauRole);
            
        } catch (SQLException e) { e.printStackTrace(); }
    }
    

    public void modifierUtilisateurComplet(Utilisateur u) {
        String sql = "UPDATE utilisateurs SET nom=?, prenom=?, email=?, specialite=? WHERE id=?";
        
        // Note : On ne modifie pas le mot de passe ici pour simplifier, 
        // ou on le fait seulement s'il n'est pas vide.
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
             
            pst.setString(1, u.getNom());
            pst.setString(2, u.getPrenom());
            pst.setString(3, u.getEmail());
            
            String role = "Developpeur"; // Par défaut
            if (u instanceof Developpeur) {
                role = ((Developpeur) u).getSpecialite();
            }
            pst.setString(4, role);
            pst.setString(5, u.getId());
            
            pst.executeUpdate();
            System.out.println("✅ Utilisateur modifié : " + u.getNom());
            
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public boolean supprimerUtilisateur(String idUtilisateur) {
        try (Connection con = DatabaseConnection.getConnection()) {
            // 1. Désassigner les tâches
            try (PreparedStatement pst = con.prepareStatement("UPDATE taches SET assigne_id = NULL WHERE assigne_id = ?")) {
                pst.setString(1, idUtilisateur); pst.executeUpdate();
            }
            // 2. Supprimer les commentaires
            try (PreparedStatement pst = con.prepareStatement("DELETE FROM commentaires WHERE auteur = (SELECT nom FROM utilisateurs WHERE id = ?)")) {
                pst.setString(1, idUtilisateur); pst.executeUpdate();
            }
            // 3. Supprimer les projets du Chef
            List<String> projetsDuChef = new ArrayList<>();
            try (PreparedStatement pst = con.prepareStatement("SELECT id FROM projets WHERE chef_id = ?")) {
                pst.setString(1, idUtilisateur);
                ResultSet rs = pst.executeQuery();
                while(rs.next()) projetsDuChef.add(rs.getString("id"));
            }
            for (String pid : projetsDuChef) supprimerProjet(pid); 

            // 4. Supprimer l'utilisateur
            try (PreparedStatement pst = con.prepareStatement("DELETE FROM utilisateurs WHERE id = ?")) {
                pst.setString(1, idUtilisateur);
                int rows = pst.executeUpdate();
                if (rows > 0) {
                    utilisateurs.removeIf(u -> u.getId().equals(idUtilisateur));
                    System.out.println("✅ Utilisateur supprimé : " + idUtilisateur);
                    return true;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // =========================================================================
    // 2. LOGS
    // =========================================================================

    public void logAction(String type, String message) {
        String sql = "INSERT INTO logs_audit (auteur, action) VALUES (?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            String auteur = (utilisateurConnecte != null) ? utilisateurConnecte.getNom() : "Système";
            pst.setString(1, auteur);
            pst.setString(2, "[" + type + "] " + message);
            pst.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<String> getLogsAudit() {
        List<String> logs = new ArrayList<>();
        String sql = "SELECT * FROM logs_audit ORDER BY date_action DESC LIMIT 50";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM HH:mm");
            while(rs.next()) {
                Timestamp ts = rs.getTimestamp("date_action");
                String dateStr = (ts != null) ? ts.toLocalDateTime().format(fmt) : "?";
                logs.add(dateStr + " - " + rs.getString("auteur") + " : " + rs.getString("action"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return logs;
    }

    // =========================================================================
    // 3. PROJETS
    // =========================================================================

    public Projet creerProjet(String nom, Utilisateur manager) {
        Projet nouveauProjet = new Projet(nom, manager);
        String sql = "INSERT INTO projets (id, nom, chef_id) VALUES (?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, nouveauProjet.getId());
            pst.setString(2, nouveauProjet.getNom());
            pst.setString(3, manager.getId());
            pst.executeUpdate();
            this.projets.put(nouveauProjet.getId(), nouveauProjet);
        } catch (SQLException e) { e.printStackTrace(); }
        return nouveauProjet;
    }
    
    public void supprimerProjet(String idProjet) {
        try (Connection con = DatabaseConnection.getConnection()) {
            try (PreparedStatement pst = con.prepareStatement("DELETE FROM commentaires WHERE tache_id IN (SELECT id FROM taches WHERE projet_id = ?)")) {
                pst.setString(1, idProjet); pst.executeUpdate();
            }
            try (PreparedStatement pst = con.prepareStatement("DELETE FROM pieces_jointes WHERE tache_id IN (SELECT id FROM taches WHERE projet_id = ?)")) {
                pst.setString(1, idProjet); pst.executeUpdate();
            }
            try (PreparedStatement pst = con.prepareStatement("DELETE FROM membres_projet WHERE projet_id = ?")) {
                pst.setString(1, idProjet); pst.executeUpdate();
            }
            try (PreparedStatement pst = con.prepareStatement("DELETE FROM taches WHERE projet_id = ?")) {
                pst.setString(1, idProjet); pst.executeUpdate();
            }
            try (PreparedStatement pst = con.prepareStatement("DELETE FROM sprints WHERE projet_id = ?")) {
                pst.setString(1, idProjet); pst.executeUpdate();
            }
            try (PreparedStatement pst = con.prepareStatement("DELETE FROM projets WHERE id = ?")) {
                pst.setString(1, idProjet); pst.executeUpdate();
                projets.remove(idProjet);
                System.out.println("🗑️ Projet supprimé : " + idProjet);
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // =========================================================================
    // 4. SPRINTS
    // =========================================================================

    public void creerSprint(String idProjet, String nom, String dateDebutStr, String dateFinStr) {
        String sql = "INSERT INTO sprints (id, nom, date_debut, date_fin, projet_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            String idSprint = java.util.UUID.randomUUID().toString();
            pst.setString(1, idSprint);
            pst.setString(2, nom);
            pst.setDate(3, java.sql.Date.valueOf(dateDebutStr));
            pst.setDate(4, java.sql.Date.valueOf(dateFinStr));
            pst.setString(5, idProjet);
            pst.executeUpdate();
            
            Projet p = projets.get(idProjet);
            if (p != null) {
                Sprint s = new Sprint(nom, java.time.LocalDate.parse(dateDebutStr), java.time.LocalDate.parse(dateFinStr));
                s.setId(idSprint);
                p.ajouterSprint(s);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
    
    public List<Sprint> getSprintsDuProjet(String idProjet) {
        List<Sprint> liste = new ArrayList<>();
        String sql = "SELECT * FROM sprints WHERE projet_id = ? ORDER BY date_debut DESC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, idProjet);
            ResultSet rs = pst.executeQuery();
            while(rs.next()) {
                Sprint s = new Sprint(rs.getString("nom"), 
                    rs.getDate("date_debut").toLocalDate(), 
                    rs.getDate("date_fin").toLocalDate());
                s.setId(rs.getString("id"));
                liste.add(s);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    // =========================================================================
    // 5. TACHES
    // =========================================================================

    public void creerBug(String idProjet, String titre, String description, Priorite priorite, String version, TypeBug type) {
        Projet p = projets.get(idProjet);
        if (p == null) return;
        Bug b = new Bug(titre, description, priorite, this.utilisateurConnecte, version, type);
        sauvegarderTacheSQL(b, idProjet);
        p.ajouterTache(b);
    }
    
    private void sauvegarderTacheSQL(Tache t, String idProjet) {
        String sql = "INSERT INTO taches (id, titre, description, statut, priorite, projet_id, assigne_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, t.getId());
            pst.setString(2, t.getTitre());
            pst.setString(3, t.getDescription());
            pst.setString(4, t.getStatut().name());
            pst.setString(5, t.getPriorite().name());
            pst.setString(6, idProjet);
            pst.setString(7, null);
            pst.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public boolean assignerTacheGlobale(String idTache, Utilisateur dev) {
        if (!(dev instanceof Developpeur)) return false;
        String sql = "UPDATE taches SET assigne_id = ? WHERE id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, dev.getId());
            pst.setString(2, idTache);
            int rows = pst.executeUpdate();
            if (rows == 0) return false;
            
            for (Projet p : projets.values()) {
                for (Tache t : p.getBacklog()) {
                    if (t.getId().equals(idTache)) {
                        t.assignerA((Developpeur) dev);
                        return true;
                    }
                }
            }
            return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean changerStatutTache(String idTache, Status nouveauStatut) {
        String sql = "UPDATE taches SET statut = ? WHERE id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, nouveauStatut.name());
            pst.setString(2, idTache);
            int rows = pst.executeUpdate();
            if (rows > 0) {
                 for (Projet p : projets.values()) {
                    for (Tache t : p.getBacklog()) {
                        if (t.getId().equals(idTache)) {
                            t.changerStatut(nouveauStatut);
                            return true;
                        }
                    }
                }
            }
            return rows > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
    
    // =========================================================================
    // 6. GESTION EQUIPE & COMMENTAIRES (CRUCIAL)
    // =========================================================================

    public void ajouterMembreAuProjet(String idProjet, String idUser) {
        String sql = "INSERT INTO membres_projet (projet_id, user_id) VALUES (?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, idProjet);
            pst.setString(2, idUser);
            pst.executeUpdate();
            System.out.println("✅ Membre ajouté : " + idUser);
        } catch (SQLException e) { 
            System.err.println("⚠️ Erreur ajout membre (Probable doublon ou table manquante) : " + e.getMessage()); 
        }
    }

    public void retirerMembreDuProjet(String idProjet, String idUser) {
        String sql = "DELETE FROM membres_projet WHERE projet_id = ? AND user_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, idProjet);
            pst.setString(2, idUser);
            pst.executeUpdate();
            System.out.println("✅ Membre retiré : " + idUser);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public boolean estMembreDuProjet(String idProjet, String idUser) {
        String sql = "SELECT 1 FROM membres_projet WHERE projet_id = ? AND user_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, idProjet);
            pst.setString(2, idUser);
            ResultSet rs = pst.executeQuery();
            return rs.next();
        } catch (SQLException e) { return false; }
    }
    
    public List<Utilisateur> getMembresDuProjet(String idProjet) {
        List<Utilisateur> membres = new ArrayList<>();
        String sql = "SELECT u.* FROM utilisateurs u JOIN membres_projet mp ON u.id = mp.user_id WHERE mp.projet_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, idProjet);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) membres.add(mapResultSetToUser(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return membres;
    }
    
    public List<Utilisateur> getDeveloppeursSeulement() {
        List<Utilisateur> devs = new ArrayList<>();
        for (Utilisateur u : utilisateurs) {
            if (u instanceof Developpeur) {
                String spec = ((Developpeur) u).getSpecialite();
                if (!"Manager".equalsIgnoreCase(spec) && !"Chef".equalsIgnoreCase(spec)) {
                    devs.add(u);
                }
            }
        }
        return devs;
    }

    public void ajouterCommentaireBDD(String idTache, String auteur, String message) {
        String sql = "INSERT INTO commentaires (auteur, message, date_creation, tache_id) VALUES (?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, auteur);
            pst.setString(2, message);
            pst.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            pst.setString(4, idTache);
            pst.executeUpdate();
            
            for (Projet p : projets.values()) {
                for (Tache t : p.getBacklog()) {
                    if (t.getId().equals(idTache)) {
                        t.ajouterCommentaire(new Commentaire(auteur, message));
                    }
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }
    
    public void ajouterPieceJointe(String idTache, File fichierOriginal) {
        try {
            File dossierUploads = new File("uploads");
            if (!dossierUploads.exists()) dossierUploads.mkdir();
            String nomUnique = System.currentTimeMillis() + "_" + fichierOriginal.getName();
            File destination = new File(dossierUploads, nomUnique);
            Files.copy(fichierOriginal.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);

            String sql = "INSERT INTO pieces_jointes (nom_fichier, chemin_fichier, tache_id) VALUES (?, ?, ?)";
            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setString(1, fichierOriginal.getName());
                pst.setString(2, destination.getPath());
                pst.setString(3, idTache);
                pst.executeUpdate();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public List<PieceJointe> getPiecesJointes(String idTache) {
        List<PieceJointe> liste = new ArrayList<>();
        String sql = "SELECT * FROM pieces_jointes WHERE tache_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, idTache);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                liste.add(new PieceJointe(rs.getInt("id"), rs.getString("nom_fichier"), rs.getString("chemin_fichier")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    // =========================================================================
    // 7. LOADERS & MAPPERS
    // =========================================================================

    private void chargerUtilisateursDepuisBDD() {
        utilisateurs.clear();
        String sql = "SELECT * FROM utilisateurs";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) utilisateurs.add(mapResultSetToUser(rs));
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void chargerProjetsDepuisBDD() {
        projets.clear();
        String sql = "SELECT * FROM projets";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("id");
                String nom = rs.getString("nom");
                Utilisateur chef = getUtilisateurParId(rs.getString("chef_id"));
                Projet p = new Projet(nom, chef);
                p.setId(id);
                chargerSprintsDuProjet(p, con);
                chargerTachesDuProjet(p, con);
                projets.put(id, p);
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void chargerSprintsDuProjet(Projet p, Connection con) throws SQLException {
        String sql = "SELECT * FROM sprints WHERE projet_id = ?";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, p.getId());
            try (ResultSet rs = pst.executeQuery()) {
                while(rs.next()) {
                    Sprint s = new Sprint(rs.getString("nom"), 
                        rs.getDate("date_debut").toLocalDate(), 
                        rs.getDate("date_fin").toLocalDate());
                    s.setId(rs.getString("id"));
                    p.ajouterSprint(s);
                }
            }
        }
    }
    

    public void updateSprint(String idSprint, String nouveauNom, String nouvDebut, String nouvFin) {
        String sql = "UPDATE sprints SET nom=?, date_debut=?, date_fin=? WHERE id=?";
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
             
            pst.setString(1, nouveauNom);
            pst.setDate(2, java.sql.Date.valueOf(nouvDebut));
            pst.setDate(3, java.sql.Date.valueOf(nouvFin));
            pst.setString(4, idSprint);
            
            pst.executeUpdate();
            System.out.println("✅ Sprint mis à jour : " + nouveauNom);

            // Mise à jour de la mémoire locale (pour rafraîchissement immédiat)
            // On parcourt tous les projets pour trouver le sprint et le modifier
            for(Projet p : projets.values()) {
                for(Sprint s : p.getSprints()) {
                    if(s.getId().equals(idSprint)) {
                        s.setNom(nouveauNom);
                        s.setDateDebut(java.time.LocalDate.parse(nouvDebut));
                        s.setDateFin(java.time.LocalDate.parse(nouvFin));
                        break;
                    }
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Erreur date format (YYYY-MM-DD) ou SQL");
        }
    }
    
    // Petite méthode utilitaire pour retrouver un sprint par son ID
    public Sprint getSprintById(String idSprint) {
        for(Projet p : projets.values()) {
            for(Sprint s : p.getSprints()) {
                if(s.getId().equals(idSprint)) return s;
            }
        }
        return null;
    }

    private void chargerTachesDuProjet(Projet p, Connection con) throws SQLException {
        String sql = "SELECT * FROM taches WHERE projet_id = ?";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, p.getId());
            try (ResultSet rs = pst.executeQuery()) {
                while(rs.next()) {
                    Priorite prio = Priorite.valueOf(rs.getString("priorite"));
                    Status statut = Status.valueOf(rs.getString("statut"));
                    Bug b = new Bug(rs.getString("titre"), rs.getString("description"), prio, null, "v1.0", TypeBug.BACKEND);
                    b.setId(rs.getString("id"));
                    b.changerStatut(statut);
                    
                    String assigneId = rs.getString("assigne_id");
                    if (assigneId != null) {
                        Utilisateur dev = getUtilisateurParId(assigneId);
                        if (dev instanceof Developpeur) b.assignerA((Developpeur) dev);
                    }
                    chargerCommentairesTache(b, con);
                    p.ajouterTache(b);
                }
            }
        }
    }
    
    private void chargerCommentairesTache(Tache t, Connection con) throws SQLException {
        String sql = "SELECT * FROM commentaires WHERE tache_id = ?";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, t.getId());
            try (ResultSet rs = pst.executeQuery()) {
                while(rs.next()) t.ajouterCommentaire(new Commentaire(rs.getString("auteur"), rs.getString("message")));
            }
        }
    }

    private Utilisateur mapResultSetToUser(ResultSet rs) throws SQLException {
        String nom = rs.getString("nom");
        String prenom = rs.getString("prenom");
        String email = rs.getString("email");
        String password = rs.getString("password");
        String id = rs.getString("id");
        boolean actif = rs.getBoolean("actif");
        
        String specialite = rs.getString("specialite");
        if (specialite == null || specialite.trim().isEmpty()) specialite = "Developpeur";

        Developpeur u = new Developpeur(nom, prenom, email, specialite);
        u.setId(id);
        u.setMotDePasse(password);
        u.setActif(actif);
        return u;
    }

    public Utilisateur getUtilisateurParId(String id) {
        for (Utilisateur u : utilisateurs) if (u.getId().equals(id)) return u;
        return null; 
    }
    
    public Map<String, Projet> getProjets() { return projets; }
    public List<Utilisateur> getUtilisateurs() { return utilisateurs; }
    public Utilisateur getUtilisateurConnecte() { return utilisateurConnecte; }
}