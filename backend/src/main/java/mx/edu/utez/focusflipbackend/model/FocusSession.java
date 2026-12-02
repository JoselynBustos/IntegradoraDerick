package mx.edu.utez.focusflipbackend.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class FocusSession {
    private int id;

    @JsonProperty("oci_code")
    private String ociCode;

    @JsonProperty("user_matricula")
    private String userMatricula;

    private String asignatura;

    @JsonProperty("duracion_minutos")
    private int duracionMinutos;

    private String notas;
    private String fecha;

    @JsonProperty("promedio_lux")
    private float promedioLux;

    @JsonProperty("sensor_modo")
    private String sensorModo;

    public FocusSession() {}

    public FocusSession(int id, String ociCode, String userMatricula, String asignatura,
                        int duracionMinutos, String notas, String fecha,
                        float promedioLux, String sensorModo) {
        this.id = id;
        this.ociCode = ociCode;
        this.userMatricula = userMatricula;
        this.asignatura = asignatura;
        this.duracionMinutos = duracionMinutos;
        this.notas = notas;
        this.fecha = fecha;
        this.promedioLux = promedioLux;
        this.sensorModo = sensorModo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getOciCode() { return ociCode; }
    public void setOciCode(String ociCode) { this.ociCode = ociCode; }

    public String getUserMatricula() { return userMatricula; }
    public void setUserMatricula(String userMatricula) { this.userMatricula = userMatricula; }

    public String getAsignatura() { return asignatura; }
    public void setAsignatura(String asignatura) { this.asignatura = asignatura; }

    public int getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(int duracionMinutos) { this.duracionMinutos = duracionMinutos; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public float getPromedioLux() { return promedioLux; }
    public void setPromedioLux(float promedioLux) { this.promedioLux = promedioLux; }

    public String getSensorModo() { return sensorModo; }
    public void setSensorModo(String sensorModo) { this.sensorModo = sensorModo; }
}
