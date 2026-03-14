package com.example.ecolim2.models;

public class ReporteLugar {
    private int    id;
    private String descripcion;
    private String fotoPath;
    private String estado;   // "Pendiente" o "Resuelto"
    private String fecha;
    private int    userId;

    public ReporteLugar() {}

    public ReporteLugar(String descripcion, String fotoPath,
                        String estado, String fecha, int userId) {
        this.descripcion = descripcion;
        this.fotoPath    = fotoPath;
        this.estado      = estado;
        this.fecha       = fecha;
        this.userId      = userId;
    }

    public int    getId()          { return id; }
    public void   setId(int id)    { this.id = id; }

    public String getDescripcion()             { return descripcion; }
    public void   setDescripcion(String d)     { this.descripcion = d; }

    public String getFotoPath()                { return fotoPath; }
    public void   setFotoPath(String f)        { this.fotoPath = f; }

    public String getEstado()                  { return estado; }
    public void   setEstado(String e)          { this.estado = e; }

    public String getFecha()                   { return fecha; }
    public void   setFecha(String f)           { this.fecha = f; }

    public int    getUserId()                  { return userId; }
    public void   setUserId(int u)             { this.userId = u; }

    public String getEstadoIcon() {
        return "Resuelto".equals(estado) ? "✅" : "⏳";
    }
}