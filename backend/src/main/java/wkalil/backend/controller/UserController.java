package wkalil.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import wkalil.backend.service.RagService;

import java.util.Map;

@RestController
@CrossOrigin(originPatterns = "*")
public class UserController {

    private final RagService ragService;

    public UserController(RagService ragService) {
        this.ragService = ragService;
    }

    @GetMapping("/api/role")
    public Map<String, String> role(Authentication authentication) {

        String role = authentication.getAuthorities()
                .stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse("NO_ROLE");

        return  Map.of("role", role);
    }

    @GetMapping("/api/hello")
    @PreAuthorize("hasRole('USER')")
    public String hello(JwtAuthenticationToken token) {

        String name = token.getToken().getClaim("name");
        String email = token.getToken().getClaim("email");

        return "Hello, %s, your email is %s.".formatted(name, email);
    }

    @PostMapping("/api/user/chat")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<String> testRag(JwtAuthenticationToken token, @RequestBody String message) {
        String email = token.getToken().getClaim("email");
        var response = ragService.answerQuestion(email, message);

        return ResponseEntity.ok(response);
    }
}
