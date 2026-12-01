package logic;

import contracts.UserRepository;
import exceptions.PersistenceException;
import exceptions.ValidationException;
import java.util.Optional;
import model.User;
import model.UserSession;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import org.junit.Before;
import org.junit.Test;

public class LoginServiceTest {
    private SessionManager sessionManager;

    @Before
    public void setUp() {
        sessionManager = new SessionManager();
    }

    @Test
    public void adminLoginStartsSession() {
        UserRepository repository = (username, password, division) -> {
            assertEquals("admin", username);
            assertEquals("password", password);
            assertEquals("Admin", division);
            return Optional.of(new User(1, "admin", "Admin"));
        };
        LoginService service = new LoginService(repository, sessionManager);

        Optional<UserSession> session = service.authenticate("admin", "password", new String("Admin"));

        assertEquals(Optional.of(new UserSession(1, "admin", "Admin")), session);
        assertEquals(session, sessionManager.getCurrentSession());
    }

    @Test
    public void wrongCredentialsLeaveNoActiveSession() {
        LoginService service = new LoginService((u, p, d) -> Optional.empty(), sessionManager);
        sessionManager.startSession(new UserSession(1, "admin", "Admin"));

        assertEquals(Optional.empty(), service.authenticate("admin", "wrong", "Admin"));
        assertEquals(Optional.empty(), sessionManager.getCurrentSession());
    }

    @Test
    public void salesCannotAccessTheMainMenu() {
        LoginService service = new LoginService(
                (u, p, d) -> Optional.of(new User(2, "sales", "Sales")), sessionManager);

        assertEquals(Optional.empty(), service.authenticate("sales", "password", "Sales"));
        assertEquals(Optional.empty(), sessionManager.getCurrentSession());
    }

    @Test
    public void blankFieldsAreRejectedBeforeLookingUpTheUser() {
        LoginService service = new LoginService((u, p, d) -> {
            throw new AssertionError("The repository should not be called.");
        }, sessionManager);

        assertThrows(ValidationException.class, () -> service.authenticate(" ", "password", "Admin"));
        assertThrows(ValidationException.class, () -> service.authenticate("admin", "", "Admin"));
        assertThrows(ValidationException.class, () -> service.authenticate("admin", "password", null));
    }

    @Test
    public void databaseFailureIsReported() {
        PersistenceException error = new PersistenceException("Database unavailable.", null);
        LoginService service = new LoginService((u, p, d) -> {
            throw error;
        }, sessionManager);

        assertEquals(error, assertThrows(PersistenceException.class,
                () -> service.authenticate("admin", "password", "Admin")));
        assertEquals(Optional.empty(), sessionManager.getCurrentSession());
    }

    @Test
    public void logoutClearsActiveSession() {
        LoginService service = new LoginService(
                (u, p, d) -> Optional.of(new User(1, "admin", "Admin")), sessionManager);
        service.authenticate("admin", "password", "Admin");

        service.logout();

        assertEquals(Optional.empty(), sessionManager.getCurrentSession());
    }
}
