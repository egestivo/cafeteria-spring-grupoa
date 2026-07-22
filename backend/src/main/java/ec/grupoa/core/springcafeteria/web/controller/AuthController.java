package ec.grupoa.core.springcafeteria.web.controller;

import ec.grupoa.core.springcafeteria.dto.auth.LoginRequest;
import ec.grupoa.core.springcafeteria.dto.auth.LoginResponse;
import ec.grupoa.core.springcafeteria.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}
