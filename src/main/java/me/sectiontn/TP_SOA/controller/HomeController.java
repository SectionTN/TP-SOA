package me.sectiontn.TP_SOA.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Page d'accueil : documente les endpoints de l'API.
 */
@RestController
public class HomeController {

    @GetMapping("/")
    public Map<String, Object> info() {
        Map<String, String> endpoints = new LinkedHashMap<>();
        endpoints.put("login (public)", "POST /api/auth/login  -  Basic Auth Rayen/Rayen1234, retourne un jeton JWT");
        endpoints.put("lister (public)", "GET /api/students");
        endpoints.put("detail (public)", "GET /api/students/{id}");
        endpoints.put("ajouter (JWT)", "POST /api/students  -  Authorization: Bearer <token>");
        endpoints.put("modifier (JWT)", "PUT /api/students/{id}  -  Authorization: Bearer <token>");
        endpoints.put("supprimer (JWT)", "DELETE /api/students/{id}  -  Authorization: Bearer <token>");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("application", "TP-SOA - API de gestion des etudiants (Rayen Sbai)");
        body.put("documentation", "/swagger-ui.html");
        body.put("endpoints", endpoints);
        return body;
    }
}
