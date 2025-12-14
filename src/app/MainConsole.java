/*package app;


import com.jira.enums.Priorite;

import com.jira.enums.TypeBug;

import models.Developpeur;
import models.Projet;
import models.Utilisateur;
import service.JiraService;

public class MainConsole {

    public static void main(String[] args) {
    	com.jira.db.DatabaseConnection.getConnection();
    	
        System.out.println("=== DÉMARRAGE DU TEST MINI-JIRA ===");

        // 1. Initialisation du Service
        JiraService service = new JiraService();

        try {
            // 2. Création des acteurs
            System.out.println("\n[1] Création des utilisateurs...");
            Utilisateur chef = new Developpeur("Dupont", "Jean", "chef@jira.com", "Gestion");
            Developpeur dev = new Developpeur("Martin", "Alice", "alice@jira.com", "Backend");

            service.inscrireUtilisateur(chef);
            service.inscrireUtilisateur(dev);
            
            // 3. Connexion (Simulation)
            System.out.println("\n[2] Connexion du chef de projet...");
            service.seConnecter("chef@jira.com", "1234");

            // 4. Création d'un Projet
            System.out.println("\n[3] Création du projet 'Alpha'...");
            Projet projetAlpha = service.creerProjet("Projet Alpha", chef);
            String idProjet = projetAlpha.getId(); // On garde l'ID pour la suite

            // 5. Création de Tickets
            System.out.println("\n[4] Ajout des tickets...");
            service.creerBug(idProjet, "Ecran noir au démarrage", "L'appli plante", Priorite.CRITIQUE, "v1.0", TypeBug.FRONTEND);
            service.creerStory(idProjet, "Ajout Panier", "Pouvoir acheter des items", Priorite.HAUTE, 5);

            // 6. Assignation
            System.out.println("\n[5] Assignation d'une tâche à Alice...");
            // On récupère l'ID du premier bug créé (un peu triche pour le test console)
            String idBug = projetAlpha.getBacklog().get(0).getId();
            service.assignerTache(idProjet, idBug, dev);

            // 7. Vérification finale
            System.out.println("\n=== ÉTAT FINAL DU PROJET ===");
            System.out.println(projetAlpha); // Affiche le toString() du projet
            System.out.println("Détail du Backlog :");
            projetAlpha.getBacklog().forEach(t -> System.out.println(" - " + t));

        } catch (Exception e) {
            System.err.println("ERREUR CRITIQUE : " + e.getMessage());
            e.printStackTrace();
        }
    }
}*/