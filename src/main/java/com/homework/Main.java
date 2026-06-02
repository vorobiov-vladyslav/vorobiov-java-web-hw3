package com.homework;

import com.homework.model.Client;
import org.flywaydb.core.Flyway;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        Flyway flyway = Flyway.configure()
                .dataSource(Database.URL, Database.USER, Database.PASSWORD)
                .locations("classpath:db/migration")
                .load();
        flyway.migrate();

        ClientService service = new ClientService(Database.getInstance().getConnection());

        System.out.println("\n=== Клієнти після міграцій ===");
        service.listAll().forEach(System.out::println);

        long newId = service.create("Acme Corporation");
        System.out.println("\nСтворено клієнта з id=" + newId);
        System.out.println("getById(" + newId + ") -> " + service.getById(newId));

        service.setName(newId, "Acme Corp (renamed)");
        System.out.println("Після setName -> " + service.getById(newId));

        System.out.println("\n=== Усі клієнти ===");
        List<Client> all = service.listAll();
        all.forEach(System.out::println);

        service.deleteById(newId);
        System.out.println("\nКлієнта id=" + newId + " видалено. Залишилось: "
                + service.listAll().size());

        try {
            service.getById(999_999);
        } catch (ClientNotFoundException e) {
            System.out.println("\nОчікуваний виняток: " + e.getMessage());
        }
        try {
            service.create(" ");
        } catch (IllegalArgumentException e) {
            System.out.println("Очікувана помилка валідації: " + e.getMessage());
        }
    }
}
