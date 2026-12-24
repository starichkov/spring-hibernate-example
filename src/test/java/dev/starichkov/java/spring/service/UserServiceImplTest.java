package dev.starichkov.java.spring.service;

import dev.starichkov.java.spring.dao.UserDAO;
import dev.starichkov.java.spring.entities.User;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class UserServiceImplTest {

    private final RecordingUserDAO userDAO = new RecordingUserDAO();
    private final UserService userService = new UserServiceImpl(userDAO);

    @Test
    void updateUserDelegatesToUpdate() {
        User user = new User("Leia", "Organa");

        userService.updateUser(user);

        assertSame(user, userDAO.updatedUser);
    }

    @Test
    void removeUserDelegatesToRemove() {
        userService.removeUser(42);

        assertEquals(42, userDAO.removedId);
    }

    private static final class RecordingUserDAO implements UserDAO {
        private User updatedUser;
        private int removedId;

        @Override
        public User get(int id) {
            return null;
        }

        @Override
        public void create(User user) {
        }

        @Override
        public void remove(int id) {
            removedId = id;
        }

        @Override
        public void update(User user) {
            updatedUser = user;
        }

        @Override
        public Collection<User> getAll() {
            return List.of();
        }
    }
}