package mx.edu.utez.focusflipbackend.controller;

import mx.edu.utez.focusflipbackend.model.User;
import mx.edu.utez.focusflipbackend.service.FocusFlipService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final FocusFlipService service;

    public AuthController(FocusFlipService service) {
        this.service = service;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> body) {
        String matricula = body.getOrDefault("matricula", "").trim();
        String nombre = body.getOrDefault("nombre_completo", "").trim();
        String correo = body.getOrDefault("correo", "").trim();
        String password = body.getOrDefault("password", "");

        if (matricula.isEmpty() || nombre.isEmpty() || correo.isEmpty() || password.length() < 6) {
            return buildResponse(HttpStatus.BAD_REQUEST, false, "Completa todos los campos (contraseña mín. 6 caracteres).", null);
        }
        if (service.findUserByIdentifier(correo).isPresent() || service.findUserByIdentifier(matricula).isPresent()) {
            return buildResponse(HttpStatus.CONFLICT, false, "El correo o la matrícula ya están registrados.", null);
        }

        User created = service.registerUser(matricula, nombre, correo, password);
        return buildResponse(HttpStatus.CREATED, true, "Usuario registrado correctamente.", created);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String identifier = body.getOrDefault("correo", "").trim();
        String password = body.getOrDefault("password", "");

        Optional<User> found = service.findUserByIdentifier(identifier);
        if (found.isEmpty()) {
            return buildResponse(HttpStatus.NOT_FOUND, false, "Usuario no registrado. Crea una cuenta primero.", null);
        }
        if (!service.verifyPassword(found.get(), password)) {
            return buildResponse(HttpStatus.UNAUTHORIZED, false, "Contraseña incorrecta. Verifica tus datos.", null);
        }

        return buildResponse(HttpStatus.OK, true, "Inicio de sesión exitoso.", found.get());
    }

    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, boolean success, String message, User user) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        response.put("message", message);
        if (user != null) {
            response.put("user", user);
        }
        return ResponseEntity.status(status).body(response);
    }
}
