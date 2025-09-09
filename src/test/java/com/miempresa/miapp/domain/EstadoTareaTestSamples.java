package com.miempresa.miapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class EstadoTareaTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static EstadoTarea getEstadoTareaSample1() {
        return new EstadoTarea().id(1L).nombre("nombre1");
    }

    public static EstadoTarea getEstadoTareaSample2() {
        return new EstadoTarea().id(2L).nombre("nombre2");
    }

    public static EstadoTarea getEstadoTareaRandomSampleGenerator() {
        return new EstadoTarea().id(longCount.incrementAndGet()).nombre(UUID.randomUUID().toString());
    }
}
