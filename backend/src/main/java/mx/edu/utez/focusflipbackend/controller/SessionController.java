package mx.edu.utez.focusflipbackend.controller;

import mx.edu.utez.focusflipbackend.model.FocusSession;
import mx.edu.utez.focusflipbackend.service.FocusFlipService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class SessionController {

    private final FocusFlipService service;

    public SessionController(FocusFlipService service) {
        this.service = service;
    }

    // READ: Consultar historial de sesiones enfocadas del usuario
    @GetMapping("/sessions")
    public List<FocusSession> getSessions(
            @RequestParam(name = "user_matricula", required = false) String userMatricula
    ) {
        return service.getSessionsByUser(userMatricula);
    }

    // CREATE: Registrar nueva sesión de estudio
    @PostMapping("/sessions")
    public ResponseEntity<FocusSession> createSession(@RequestBody FocusSession request) {
        FocusSession created = service.createSession(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // UPDATE: Editar notas de una sesión existente
    @PutMapping("/sessions/{id}")
    public ResponseEntity<FocusSession> updateSession(
            @PathVariable int id,
            @RequestBody FocusSession request
    ) {
        return service.updateSession(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE: Borrar sesión de prueba
    @DeleteMapping("/sessions/{id}")
    public ResponseEntity<Void> deleteSession(@PathVariable int id) {
        service.deleteSession(id);
        return ResponseEntity.noContent().build();
    }

    // UPDATE META: Actualizar meta diaria de concentración
    @PutMapping("/goals")
    public ResponseEntity<Map<String, Object>> updateDailyGoal(@RequestBody Map<String, Object> body) {
        String matricula = String.valueOf(body.getOrDefault("user_matricula", ""));
        int goalMinutes = Integer.parseInt(String.valueOf(body.getOrDefault("daily_goal_minutes", 120)));
        service.updateDailyGoal(matricula, goalMinutes);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "daily_goal_minutes", goalMinutes
        ));
    }
}
