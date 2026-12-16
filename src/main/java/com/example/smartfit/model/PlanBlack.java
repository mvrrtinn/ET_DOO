package com.example.smartfit.model;

public class PlanBlack extends Membresia {
    private int invitadoMes;
    private boolean accesoMasaje;

    public PlanBlack(String codigo, String estado, Socio socio, int invitadosMes, boolean accesoMasaje) {
        super(codigo, estado, socio);
        setInvitadoMes(invitadosMes);
        this.accesoMasaje = accesoMasaje;
    }

    @Override
    public double calcularCostoMensual() {
        return 29900 + (invitadoMes * 2000);
    }

    @Override
    public String getTipoPlan() {
        return "BLACK";
    }

    public int getInvitadoMes() {
        return invitadoMes;
    }

    public void setInvitadoMes(int invitadoMes) {
        if (invitadoMes < 0 || invitadoMes > 5) {
            throw new IllegalArgumentException("La cantidad de invitados al mes debe estar entre 0 y 5.");
        }
        this.invitadoMes = invitadoMes;
    }

    public boolean isAccesoMasaje() {
        return accesoMasaje;
    }

    public void setAccesoMasaje(boolean accesoMasaje) {
        this.accesoMasaje = accesoMasaje;
    }
}
