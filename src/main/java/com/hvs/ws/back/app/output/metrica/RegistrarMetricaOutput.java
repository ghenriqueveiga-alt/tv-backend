package com.hvs.ws.back.app.output.metrica;

/** Confirmação de gravação de uma métrica. */
public record RegistrarMetricaOutput(boolean aOk) {

    public static RegistrarMetricaOutput ok() {

        return new RegistrarMetricaOutput(true);
    }
}
