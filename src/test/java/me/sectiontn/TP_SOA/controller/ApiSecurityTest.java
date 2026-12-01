package me.sectiontn.TP_SOA.controller;

import java.time.Instant;
import java.util.Base64;
import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.web.server.ResponseStatusException;

import me.sectiontn.TP_SOA.config.SecurityConfig;
import me.sectiontn.TP_SOA.entity.StudentEntity;
import me.sectiontn.TP_SOA.repository.StudentRepository;
import me.sectiontn.TP_SOA.security.JwtService;
import me.sectiontn.TP_SOA.service.StudentService;

import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
@Import({SecurityConfig.class, JwtService.class})
class ApiSecurityTest {

    private static final String SECRET = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private StudentService studentService;

    @MockitoBean
    private StudentRepository studentRepository;

    @Test
    void homePageIsPublic() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
    }

    @Test
    void readingStudentsIsPublic() throws Exception {
        given(studentService.findAll()).willReturn(List.of(new StudentEntity("Amine", "L1")));

        mvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Amine"));
    }

    @Test
    void unknownStudentReturns404() throws Exception {
        given(studentService.findById(99L))
                .willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Étudiant introuvable"));

        mvc.perform(get("/api/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Étudiant introuvable"));
    }

    @Test
    void nonNumericIdReturns400() throws Exception {
        mvc.perform(get("/api/students/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void writeWithoutTokenReturns401() throws Exception {
        mvc.perform(put("/api/students/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginWithGoodCredentialsReturnsToken() throws Exception {
        mvc.perform(post("/api/auth/login").with(basic("Rayen", "Rayen1234")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(notNullValue()))
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @Test
    void loginWithBadPasswordReturns401() throws Exception {
        mvc.perform(post("/api/auth/login").with(basic("Rayen", "wrong")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Identifiants invalides"));
    }

    @Test
    void loginWithGetReturns405() throws Exception {
        mvc.perform(get("/api/auth/login")).andExpect(status().isMethodNotAllowed());
    }

    @Test
    void writeWithTokenReturns201() throws Exception {
        given(studentService.create(any())).willReturn(new StudentEntity("Mohamed", "L5"));

        mvc.perform(post("/api/students")
                        .header("Authorization", "Bearer " + jwtService.generateToken("Rayen"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Mohamed\",\"level\":\"L5\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("Mohamed"));
    }

    @Test
    void writeWithWrongContentTypeReturns415() throws Exception {
        mvc.perform(post("/api/students")
                        .header("Authorization", "Bearer " + jwtService.generateToken("Rayen"))
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("nom=Mohamed"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void unknownPathReturns404() throws Exception {
        mvc.perform(get("/api/unknown")).andExpect(status().isNotFound());
    }

    @Test
    void loginWithoutBasicHeaderReturns401() throws Exception {
        mvc.perform(post("/api/auth/login"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Authentification Basic requise"));
    }

    @Test
    void loginWithMalformedBasicHeaderReturns401() throws Exception {
        mvc.perform(post("/api/auth/login").header("Authorization", "Basic not-base64!"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Identifiants invalides"));
    }

    @Test
    void loginWithUnknownUserReturns401() throws Exception {
        mvc.perform(post("/api/auth/login").with(basic("Nobody", "Rayen1234")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Identifiants invalides"));
    }

    @Test
    void writeWithExpiredTokenReturns401() throws Exception {
        // Expired beyond the decoder's 60 s clock skew.
        Instant now = Instant.now();
        SecretKey key = new SecretKeySpec(Base64.getDecoder().decode(SECRET), "HmacSHA256");
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject("Rayen")
                .issuedAt(now.minusSeconds(300))
                .expiresAt(now.minusSeconds(120))
                .build();
        String expired = NimbusJwtEncoder.withSecretKey(key).build()
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();

        mvc.perform(delete("/api/students/1").header("Authorization", "Bearer " + expired))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void writeWithTamperedTokenReturns401() throws Exception {
        String token = jwtService.generateToken("Rayen");
        String tampered = token.substring(0, token.length() - 4) + "AAAA";

        mvc.perform(delete("/api/students/1").header("Authorization", "Bearer " + tampered))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updateWithTokenReturns200() throws Exception {
        given(studentService.update(eq(5L), any())).willReturn(new StudentEntity("Mohamed Ali", "M2"));

        mvc.perform(put("/api/students/5")
                        .header("Authorization", "Bearer " + jwtService.generateToken("Rayen"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Mohamed Ali\",\"level\":\"M2\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.level").value("M2"));
    }

    @Test
    void deleteWithTokenReturns204() throws Exception {
        mvc.perform(delete("/api/students/5")
                        .header("Authorization", "Bearer " + jwtService.generateToken("Rayen")))
                .andExpect(status().isNoContent());

        verify(studentService).delete(5L);
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mvc.perform(post("/api/students")
                        .header("Authorization", "Bearer " + jwtService.generateToken("Rayen"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Corps de la requête invalide ou JSON malformé"));
    }

    private static RequestPostProcessor basic(String user, String password) {
        String encoded = Base64.getEncoder().encodeToString((user + ":" + password).getBytes());
        return request -> {
            request.addHeader("Authorization", "Basic " + encoded);
            return request;
        };
    }
}
