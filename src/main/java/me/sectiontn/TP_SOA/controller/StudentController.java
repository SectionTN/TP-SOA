package me.sectiontn.TP_SOA.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import me.sectiontn.TP_SOA.config.OpenApiConfig;
import me.sectiontn.TP_SOA.entity.StudentEntity;
import me.sectiontn.TP_SOA.service.StudentService;

@RestController
@RequestMapping("/api/students")
@Tag(name = "Etudiants", description = "CRUD des étudiants : lecture publique, écriture avec JWT")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    @Operation(summary = "Lister tous les étudiants")
    public List<StudentEntity> findAll() {
        return studentService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Afficher un étudiant par son id")
    @ApiResponse(responseCode = "200", description = "Étudiant trouvé")
    @ApiResponse(responseCode = "404", description = "Étudiant introuvable")
    public StudentEntity findById(@PathVariable Long id) {
        return studentService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter un étudiant", security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    @ApiResponse(responseCode = "201", description = "Étudiant créé")
    @ApiResponse(responseCode = "401", description = "Jeton JWT manquant, invalide ou expiré")
    public StudentEntity create(@RequestBody StudentEntity student) {
        return studentService.create(student);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un étudiant", security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    @ApiResponse(responseCode = "200", description = "Étudiant modifié")
    @ApiResponse(responseCode = "401", description = "Jeton JWT manquant, invalide ou expiré")
    @ApiResponse(responseCode = "404", description = "Étudiant introuvable")
    public StudentEntity update(@PathVariable Long id, @RequestBody StudentEntity student) {
        return studentService.update(id, student);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un étudiant", security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    @ApiResponse(responseCode = "204", description = "Étudiant supprimé")
    @ApiResponse(responseCode = "401", description = "Jeton JWT manquant, invalide ou expiré")
    @ApiResponse(responseCode = "404", description = "Étudiant introuvable")
    public void delete(@PathVariable Long id) {
        studentService.delete(id);
    }
}
