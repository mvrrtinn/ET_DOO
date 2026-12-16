package com.example.smartfit.model;

public abstract class Membresia implements Renovable {
    private String codigo;
    private String estado;
    private Socio socio;

    public Membresia(String codigo, String estado, Socio socio) {
        if (codigo == null || !codigo.trim().matches("^SMF-\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener formato SMF-0000.");
        }
        if (socio == null) {
            throw new IllegalArgumentException("La membresía debe tener un socio asociado.");
        }
        String tipo = getTipoPlan();
        if (!"BLACK".equals(tipo) && !"SMART".equals(tipo)) {
            throw new IllegalArgumentException("El tipo de plan debe ser BLACK o SMART.");
        }
        this.codigo = codigo.trim().toUpperCase();
        this.estado = estado;
        this.socio = socio;
    }

    public abstract double calcularCostoMensual();
    public abstract String getTipoPlan();

    public void actualizarEstado(String nuevoEstado) {
        this.estado = nuevoEstado;
    }

    public void actualizarEstado(String nuevoEstado, boolean reiniciarCiclo) {
        this.estado = nuevoEstado;
        if (reiniciarCiclo) {
            renovarCiclo();
        }
    }

    @Override
    public void renovarCiclo() {
        this.estado = "Activa";
    }

    public String getCodigo() {
        return codigo;
    }

    public String getEstado() {
        return estado;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        if (socio == null) {
            throw new IllegalArgumentException("La membresía debe tener un socio asociado.");
        }
        this.socio = socio;
    }

    public String getNombreSocio() {
        return socio != null ? socio.getNombreCompleto() : "";
    }

    public double getCostoMensual() {
        return calcularCostoMensual();
    }
}
