package me.sectiontn.TP_SOA.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;

/**
 * Messages d'erreur JSON communs au gestionnaire global et au contrôleur /error.
 */
final class ErrorMessages {

    private ErrorMessages() {
    }

    static String forStatus(int status) {
        return switch (status) {
            case 400 -> "Requête invalide";
            case 401 -> "Authentification requise (jeton JWT manquant ou invalide)";
            case 403 -> "Accès refusé";
            case 404 -> "Ressource introuvable";
            case 405 -> "Méthode HTTP non autorisée pour cette URL";
            case 415 -> "Type de contenu non supporté (utiliser application/json)";
            default -> status >= 500 ? "Erreur interne du serveur" : "Requête refusée";
        };
    }

    static ResponseEntity<Map<String, Object>> response(int status, String message) {
        return ResponseEntity.status(status).body(Map.of("status", status, "error", message));
    }

    static ResponseEntity<Map<String, Object>> response(int status) {
        return response(status, forStatus(status));
    }
}
