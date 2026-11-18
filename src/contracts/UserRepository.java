package contracts;

import exceptions.PersistenceException;
import java.util.Optional;
import model.User;

public interface UserRepository {
    Optional<User> findByCredentials(String username, String password, String division) throws PersistenceException;
}