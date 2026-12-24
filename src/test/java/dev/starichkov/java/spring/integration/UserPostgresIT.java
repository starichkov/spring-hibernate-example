package dev.starichkov.java.spring.integration;

import dev.starichkov.java.spring.dao.UserDAO;
import dev.starichkov.java.spring.entities.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig
@ContextConfiguration(locations = "file:src/main/webapp/WEB-INF/application.xml")
@Testcontainers
class UserPostgresIT {

    @Container
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18.7-alpine3.25")
            .withDatabaseName("examples")
            .withUsername("postgres")
            .withPassword("postgres")
            .withInitScript("db/init.sql");

    @Autowired
    private UserDAO userDAO;

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("jdbc.url", () -> postgres.getJdbcUrl() + "?currentSchema=spring_hibernate");
        registry.add("jdbc.schema", () -> "spring_hibernate");
        registry.add("jdbc.username", postgres::getUsername);
        registry.add("jdbc.password", postgres::getPassword);
        registry.add("hibernate.hbm2ddl.auto", () -> "create-drop");
    }

    @Test
    void crudOperationsUsePostgresqlAndHibernate() {
        Collection<User> initialUsers = userDAO.getAll();
        assertEquals(2, initialUsers.size());

        User user = new User("Luke", "Skywalker");
        userDAO.create(user);
        assertTrue(user.getId() > 0);

        User storedUser = userDAO.get(user.getId());
        assertNotNull(storedUser);
        assertEquals("Luke", storedUser.getFirstName());

        user.setLastName("Skywalker Jr.");
        userDAO.update(user);
        assertEquals("Skywalker Jr.", userDAO.get(user.getId()).getLastName());

        userDAO.remove(user.getId());
        assertNull(userDAO.get(user.getId()));
    }
}