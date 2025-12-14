package models;

public class PieceJointe {
    private int id;
    private String nomFichier;
    private String cheminFichier;

    public PieceJointe(int id, String nomFichier, String cheminFichier) {
        this.id = id;
        this.nomFichier = nomFichier;
        this.cheminFichier = cheminFichier;
    }

    public String getNomFichier() { return nomFichier; }
    public String getCheminFichier() { return cheminFichier; }
    
    @Override
    public String toString() {
        return nomFichier; // Ce qui sera affiché dans la liste
    }
}