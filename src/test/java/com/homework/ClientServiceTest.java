package com.homework;

import com.homework.model.Client;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientServiceTest {

    private static final AtomicInteger DB_COUNTER = new AtomicInteger();

    private Connection connection;
    private ClientService service;

    @BeforeEach
    void setUp() throws Exception {
        String url = "jdbc:h2:mem:clienttest_" + DB_COUNTER.incrementAndGet()
                + ";DB_CLOSE_DELAY=-1";

        Flyway.configure()
                .dataSource(url, "sa", "")
                .locations("classpath:db/migration")
                .load()
                .migrate();

        connection = DriverManager.getConnection(url, "sa", "");
        try (Statement st = connection.createStatement()) {
            st.execute("DELETE FROM client");
        }

        service = new ClientService(connection);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (connection != null) {
            connection.close();
        }
    }

    @Test
    void create_returnsPositiveId_andStoresName() {
        long id = service.create("Acme");

        assertTrue(id > 0);
        assertEquals("Acme", service.getById(id));
    }

    @Test
    void create_trimsName() {
        long id = service.create("  Acme  ");

        assertEquals("Acme", service.getById(id));
    }

    @Test
    void setName_changesName() {
        long id = service.create("Old name");

        service.setName(id, "New name");

        assertEquals("New name", service.getById(id));
    }

    @Test
    void deleteById_removesClient() {
        long id = service.create("Temp");

        service.deleteById(id);

        assertThrows(ClientNotFoundException.class, () -> service.getById(id));
    }

    @Test
    void listAll_returnsAllCreatedClients() {
        service.create("Alpha");
        service.create("Beta");
        service.create("Gamma");

        List<Client> all = service.listAll();

        assertEquals(3, all.size());
        assertEquals(List.of("Alpha", "Beta", "Gamma"),
                all.stream().map(Client::getName).toList());
    }

    @Test
    void listAll_emptyByDefault() {
        assertEquals(0, service.listAll().size());
    }

    @Test
    void getById_missing_throws() {
        assertThrows(ClientNotFoundException.class, () -> service.getById(999));
    }

    @Test
    void setName_missing_throws() {
        assertThrows(ClientNotFoundException.class, () -> service.setName(999, "X name"));
    }

    @Test
    void deleteById_missing_throws() {
        assertThrows(ClientNotFoundException.class, () -> service.deleteById(999));
    }

    @Test
    void create_nullName_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.create(null));
    }

    @Test
    void create_blankName_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.create("   "));
    }

    @Test
    void create_tooShortName_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.create("A"));
    }

    @Test
    void getById_nonPositiveId_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.getById(0));
    }
}
