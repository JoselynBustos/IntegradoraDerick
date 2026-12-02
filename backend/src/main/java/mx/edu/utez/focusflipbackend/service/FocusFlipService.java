package mx.edu.utez.focusflipbackend.service;

import mx.edu.utez.focusflipbackend.model.FocusSession;
import mx.edu.utez.focusflipbackend.model.User;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class FocusFlipService {

    private final List<User> users = new ArrayList<>();
    private final List<FocusSession> sessions = new ArrayList<>();
    private final AtomicInteger nextSessionId = new AtomicInteger(1);

    public FocusFlipService() {
        // Inicia limpio: cada usuario nuevo comienza con 0 sesiones y 0 horas
    }

    public Optional<User> findUserByIdentifier(String identifier) {
        if (identifier == null) return Optional.empty();
        String clean = identifier.trim().toLowerCase();
        return users.stream()
                .filter(u -> u.getCorreo().equalsIgnoreCase(clean) || u.getMatricula().equalsIgnoreCase(clean))
                .findFirst();
    }

    public User registerUser(String matricula, String nombreCompleto, String correo, String password) {
        User newUser = new User(
                matricula.trim().toUpperCase(),
                nombreCompleto.trim(),
                correo.trim().toLowerCase(),
                hashPassword(password),
                120,
                LocalDate.now().toString()
        );
        users.add(newUser);
        return newUser;
    }

    public boolean verifyPassword(User user, String rawPassword) {
        return user.getPasswordHash().equals(hashPassword(rawPassword));
    }

    public void updateDailyGoal(String matricula, int minutes) {
        findUserByIdentifier(matricula).ifPresent(u -> u.setDailyGoalMinutes(minutes));
    }

    public List<FocusSession> getSessionsByUser(String userMatricula) {
        if (userMatricula == null || userMatricula.isBlank()) {
            return sessions;
        }
        String clean = userMatricula.trim();
        return sessions.stream()
                .filter(s -> s.getUserMatricula() != null && s.getUserMatricula().equalsIgnoreCase(clean))
                .toList();
    }

    public FocusSession createSession(FocusSession request) {
        int id = nextSessionId.getAndIncrement();
        String code = String.format("#SES-%02d", id);
        FocusSession created = new FocusSession(
                id,
                code,
                request.getUserMatricula(),
                request.getAsignatura(),
                request.getDuracionMinutos(),
                request.getNotas(),
                request.getFecha(),
                request.getPromedioLux(),
                request.getSensorModo()
        );
        sessions.add(0, created);
        return created;
    }

    public Optional<FocusSession> updateSession(int id, FocusSession request) {
        for (FocusSession session : sessions) {
            if (session.getId() == id) {
                if (request.getNotas() != null) {
                    session.setNotas(request.getNotas());
                }
                return Optional.of(session);
            }
        }
        return Optional.empty();
    }

    public boolean deleteSession(int id) {
        return sessions.removeIf(s -> s.getId() == id);
    }

    private String hashPassword(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : encoded) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            return raw;
        }
    }
}
