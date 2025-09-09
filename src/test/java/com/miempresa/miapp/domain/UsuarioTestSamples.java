package com.miempresa.miapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class UsuarioTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Usuario getUsuarioSample1() {
        return new Usuario().id(1L).nombreCompleto("nombreCompleto1").correo("correo1").edad(1);
    }

    public static Usuario getUsuarioSample2() {
        return new Usuario().id(2L).nombreCompleto("nombreCompleto2").correo("correo2").edad(2);
    }

    public static Usuario getUsuarioRandomSampleGenerator() {
        return new Usuario()
            .id(longCount.incrementAndGet())
            .nombreCompleto(UUID.randomUUID().toString())
            .correo(UUID.randomUUID().toString())
            .edad(intCount.incrementAndGet());
    }
}
