package tn.esprit.autoloc.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String ressource, String id) {
        this(ressource, "l'identifiant", id);
    }

    /**
     * Recherche par n'importe quel attribut : "Vehicule introuvable avec matricule '123TU4567'".
     */
    public ResourceNotFoundException(String ressource, String field, String valeur) {
        super(ressource + " introuvable avec " + field + " '" + valeur + "'");
    }
}
