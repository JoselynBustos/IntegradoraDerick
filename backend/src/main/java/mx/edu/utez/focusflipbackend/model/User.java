package mx.edu.utez.focusflipbackend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

public class User {
    private String matricula;

    @JsonProperty("nombre_completo")
    private String nombreCompleto;

    private String correo;

    @JsonIgnore
    private String passwordHash;

    @JsonProperty("daily_goal_minutes")
    private int dailyGoalMinutes = 120;

    @JsonProperty("created_at")
    private String createdAt;

    public User() {}

    public User(String matricula, String nombreCompleto, String correo, String passwordHash, int dailyGoalMinutes, String createdAt) {
        this.matricula = matricula;
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
        this.passwordHash = passwordHash;
        this.dailyGoalMinutes = dailyGoalMinutes;
        this.createdAt = createdAt;
    }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public int getDailyGoalMinutes() { return dailyGoalMinutes; }
    public void setDailyGoalMinutes(int dailyGoalMinutes) { this.dailyGoalMinutes = dailyGoalMinutes; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
