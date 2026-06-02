package com.homework;

import org.flywaydb.core.Flyway;

public class Main {

    public static void main(String[] args) {
        Flyway flyway = Flyway.configure()
                .dataSource(Database.URL, Database.USER, Database.PASSWORD)
                .locations("classpath:db/migration")
                .load();
        flyway.migrate();
    }
}
