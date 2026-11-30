package dk.kea.projekt3_gruppe_3.Service;

import dk.kea.projekt3_gruppe_3.Model.User;
import dk.kea.projekt3_gruppe_3.Repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

    @Service

    public class UserService {

        private final UserRepository userRepository;

        public UserService(UserRepository userRepository) {
            this.userRepository = userRepository;
        }

        public List<User> getAllUsers() {
            return userRepository.findAllUsers();
        }

        public User getUserById(int id) {
            return userRepository.findUserById(id);
        }

        public void saveUser(User user) {
            userRepository.saveUser(user);
        }

        public void deleteUser(String username) {
            userRepository.deleteUser(username);
        }
    }

