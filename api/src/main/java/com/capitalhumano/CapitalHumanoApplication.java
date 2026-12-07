package com.capitalhumano;

import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CapitalHumanoApplication {
    public static void main(String[] args) {
        // Java en Windows (Argentina) usa el nombre viejo "America/Buenos_Aires", que PostgreSQL
        // rechaza al conectarse ("invalid value for parameter TimeZone"). Se fija el nombre vigente.
        TimeZone.setDefault(TimeZone.getTimeZone("America/Argentina/Buenos_Aires"));
        SpringApplication.run(CapitalHumanoApplication.class, args);
    }
}
