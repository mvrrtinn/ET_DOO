package com.example.smartfit.model;

public class PlanSmart extends Membresia {
    private String sedeUnica;
    private double matriculaAnual;

    public PlanSmart(String codigo, String estado, Socio socio, String sedeUnica, double matriculaAnual) {
        super(codigo, estado, socio);
        setSedeUnica(sedeUnica);
        setMatriculaAnual(matriculaAnual);
    }

    @Override
    public double calcularCostoMensual() {
        return 19900 + (matriculaAnual / 12.0);
    }

    @Override
    public String getTipoPlan() {
        return "SMART";
    }

    public String getSedeUnica() {
        return sedeUnica;
    }

    public void setSedeUnica(String sedeUnica) {
        if (sedeUnica == null || sedeUnica.trim().isEmpty()) {
            throw new IllegalArgumentException("La sede única no puede estar vacía.");
        }
        this.sedeUnica = sedeUnica.trim();
    }

    public double getMatriculaAnual() {
        return matriculaAnual;
    }

    public void setMatriculaAnual(double matriculaAnual) {
        if (matriculaAnual < 0) {
            throw new IllegalArgumentException("La matrícula anual debe ser mayor o igual a 0.");
        }
        this.matriculaAnual = matriculaAnual;
    }
}
