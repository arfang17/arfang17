package sn.btplocation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Monolithe modulaire : chaque sous-paquet de premier niveau (auth, user, catalog, ...)
 * est un module métier. Les modules ne partagent pas leurs entités JPA entre eux :
 * ils se référencent par identifiant et passent par les services publics.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class BtpLocationApplication {

    public static void main(String[] args) {
        SpringApplication.run(BtpLocationApplication.class, args);
    }
}
