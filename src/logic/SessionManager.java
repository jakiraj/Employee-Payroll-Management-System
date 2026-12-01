package logic;

import contracts.SessionProvider;
import java.util.Optional;
import model.UserSession;

public class SessionManager implements SessionProvider {
    private static final SessionManager INSTANCE = new SessionManager();

    private UserSession currentSession;

    public static SessionManager getInstance() {
        return INSTANCE;
    }

    public void startSession(UserSession session) {
        if (session == null) {
            throw new IllegalArgumentException("Session cannot be null.");
        }
        this.currentSession = session;
    }

    @Override
    public Optional<UserSession> getCurrentSession() {
        return Optional.ofNullable(currentSession);
    }

    public void logout() {
        this.currentSession = null;
    }

}