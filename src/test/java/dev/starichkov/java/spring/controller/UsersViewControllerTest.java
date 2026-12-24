package dev.starichkov.java.spring.controller;

import dev.starichkov.java.spring.entities.User;
import dev.starichkov.java.spring.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.handler;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class UsersViewControllerTest {

    @Test
    void getAllUsersBuildsTheUsersViewModel() throws Exception {
        User obiWan = new User("Obi-Wan", "Kenobi");
        UserService userService = new StubUserService(List.of(obiWan));
        MockMvc mockMvc = standaloneSetup(new UsersViewController(userService)).build();

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(handler().handlerType(UsersViewController.class))
                .andExpect(view().name("users"))
                .andExpect(model().attribute("tableHeaders", List.of("#", "First Name", "Last Name")))
                .andExpect(model().attribute("users", List.of(obiWan)));
    }

    @Test
    void initializationAddsTheSampleUsers() {
        RecordingUserService userService = new RecordingUserService();

        new UsersViewController(userService).init();

        assertEquals(List.of("Obi-Wan Kenobi", "Darth Vader"), userService.addedUsers);
    }

    private static class StubUserService implements UserService {
        private final Collection<User> users;

        private StubUserService(Collection<User> users) {
            this.users = users;
        }

        @Override
        public void addUser(User user) {
        }

        @Override
        public void updateUser(User user) {
        }

        @Override
        public Collection<User> listUsers() {
            return users;
        }

        @Override
        public User getUserById(int id) {
            return null;
        }

        @Override
        public void removeUser(int id) {
        }
    }

    private static final class RecordingUserService extends StubUserService {
        private final List<String> addedUsers = new java.util.ArrayList<>();

        private RecordingUserService() {
            super(List.of());
        }

        @Override
        public void addUser(User user) {
            addedUsers.add(user.getFirstName() + " " + user.getLastName());
        }
    }
}