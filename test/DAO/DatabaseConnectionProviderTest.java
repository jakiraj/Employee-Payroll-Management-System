package DAO;

import java.io.IOException;
import java.sql.SQLException;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class DatabaseConnectionProviderTest {
    private static final String CONFIG_PROPERTY = "payroll.db.config";

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();
    private String previousConfig;

    @Before
    public void useDirectoryAsConfigFile() throws IOException {
        previousConfig = System.getProperty(CONFIG_PROPERTY);
        System.setProperty(CONFIG_PROPERTY, temporaryFolder.newFolder().getAbsolutePath());
    }

    @After
    public void restoreConfig() {
        if (previousConfig == null) {
            System.clearProperty(CONFIG_PROPERTY);
        } else {
            System.setProperty(CONFIG_PROPERTY, previousConfig);
        }
    }

    @Test
    public void reportsAnUnreadableConfigAsSqlException() {
        DatabaseConnectionProvider provider = new DatabaseConnectionProvider();

        SQLException error = assertThrows(SQLException.class, provider::openConnection);

        assertTrue(error.getCause() instanceof IOException);
    }

    @Test
    public void oldHelperWrapsTheSqlException() {
        IllegalStateException error = assertThrows(IllegalStateException.class, DatabaseHelper::getConnection);

        assertTrue(error.getCause() instanceof SQLException);
    }
}
