package co.edu.escuelaing.properties.controller;

import co.edu.escuelaing.properties.model.User;
import co.edu.escuelaing.properties.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    public static class LoginRequest {
        public String username;
        public String password;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        if (req.username == null || req.password == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("username y password requeridos");
        }

        boolean valid = authService.validateUser(req.username, req.password);
        if (!valid) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Credenciales inválidas");
        }

        return ResponseEntity.ok("Login exitoso");
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody LoginRequest req) {
        if (req.username == null || req.password == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("username y password requeridos");
        }

        Optional<User> existing = authService.findByUsername(req.username);
        if (existing.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("El usuario ya existe");
        }

        authService.registerUser(req.username, req.password);
        return ResponseEntity.ok("Usuario registrado exitosamente");
    }
}