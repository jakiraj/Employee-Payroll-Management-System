package logic;

import contracts.UserRepository;
import exceptions.ValidationException;
import java.util.Optional;
import model.User;
import model.UserSession;

public class LoginService {
    private final UserRepository userRepository;
    private final SessionManager sessionManager;

    public LoginService(UserRepository userRepository, SessionManager sessionManager) {
        this.userRepository = userRepository;
        this.sessionManager = sessionManager;
    }

    public Optional<UserSession> authenticate(String username, String password, String division) {
        sessionManager.logout();
        if (username == null || username.isBlank()) {
            throw new ValidationException("Username is required.");
        }
        if (password == null || password.isBlank()) {
            throw new ValidationException("Password is required.");
        }
        if (division == null || division.isBlank()) {
            throw new ValidationException("Division is required.");
        }
        if (!"Admin".equals(division)) {
            return Optional.empty();
        }

        Optional<User> matchedUser = userRepository.findByCredentials(username, password, division);
        if (matchedUser.isEmpty()) {
            return Optional.empty();
        }

        User user = matchedUser.get();
        UserSession session = new UserSession(user.getId(), user.getName(), user.getDivision());
        sessionManager.startSession(session);
        return Optional.of(session);
    }

    public void logout() {
        sessionManager.logout();
    }
}
