package employee_payroll;

import DAO.DatabaseHelper;
import DAO.DatabaseSession;
import java.awt.GraphicsEnvironment;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import logic.EmployeeService;
import model.EmployeeInfo;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.junit.Assume.assumeTrue;

public class EmployeeScreensTest {
    @Before
    public void requireDesktop() {
        assumeTrue("Enable Swing tests on a desktop with -Dtest-sys-prop.payroll.test.swing=true",
                Boolean.getBoolean("payroll.test.swing") && !GraphicsEnvironment.isHeadless());
    }

    @Test
    public void salarySearchDisplaysTheMatch() throws Exception {
        withSalaryScreen(screen -> {
            search(field(screen, "txtsearch", JTextField.class), " 1 ");

            assertEquals("Ali", field(screen, "txtln", JTextField.class).getText());
            assertEquals("15000.25", field(screen, "txtsal", JTextField.class).getText());
            assertTrue(field(screen, "btnGenSleap", JButton.class).isEnabled());
        });
    }

    @Test
    public void salarySearchClearsThePreviousMatchWhenNoEmployeeIsFound() throws Exception {
        withSalaryScreen(screen -> {
            JTextField searchBox = field(screen, "txtsearch", JTextField.class);
            search(searchBox, "1");

            search(searchBox, "999");

            assertEquals("", field(screen, "txtid", JTextField.class).getText());
            assertEquals("", field(screen, "txtsal", JTextField.class).getText());
            assertFalse(field(screen, "btnGenSleap", JButton.class).isEnabled());
        });
    }

    @Test
    public void profileSearchKeepsSurnameAndGenderSeparate() throws Exception {
        requireMySql();
        String id;
        String surname;
        String gender;
        String sql = "SELECT emp_id, l_name, gender FROM employee ORDER BY emp_id LIMIT 1";
        try (Connection connection = DatabaseHelper.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet row = statement.executeQuery()) {
            assertTrue("The integration database needs an employee", row.next());
            id = row.getString("emp_id");
            surname = row.getString("l_name");
            gender = row.getString("gender");
        }

        withEmployeeForm(screen -> {
            search(field(screen, "txtsearch", JTextField.class), id);

            assertEquals(surname, field(screen, "txtln", JTextField.class).getText());
            assertEquals("Male".equals(gender), field(screen, "rmale", JRadioButton.class).isSelected());
            assertEquals("Female".equals(gender), field(screen, "rfemale", JRadioButton.class).isSelected());
        });
    }

    @Test
    public void clearingTheProfileResetsTheOptionsAndKeepsThemVisible() throws Exception {
        requireMySql();
        withEmployeeForm(screen -> {
            JRadioButton male = field(screen, "rmale", JRadioButton.class);
            JRadioButton female = field(screen, "rfemale", JRadioButton.class);
            male.doClick();
            screen.imagePath = "selected-photo.png";

            field(screen, "btnClear", JButton.class).doClick();

            assertFalse(male.isSelected());
            assertFalse(female.isSelected());
            assertTrue(male.isVisible());
            assertTrue(female.isVisible());
            assertNull(field(screen, "gender", String.class));
            assertNull(screen.imagePath);
        });
    }

    private void withSalaryScreen(Consumer<SearchEmpSalary> check) throws Exception {
        EmployeeInfo employee = new EmployeeInfo("1", "Sara", "Ali", "1995-01-10",
                "IT", "Developer", "2020-06-01", "Engineer", "Active", new BigDecimal("15000.25"));
        EmployeeService service = new EmployeeService(id -> "1".equals(id)
                ? Optional.of(employee) : Optional.empty());
        SwingUtilities.invokeAndWait(() -> {
            SearchEmpSalary screen = new SearchEmpSalary(service);
            try {
                check.accept(screen);
            } finally {
                screen.dispose();
            }
        });
    }

    private void withEmployeeForm(Consumer<addEmployee> check) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            addEmployee screen = new addEmployee();
            DatabaseSession session = field(screen, "database", DatabaseSession.class);
            try (Connection connection = field(session, "con", Connection.class)) {
                check.accept(screen);
            } catch (SQLException e) {
                throw new AssertionError(e);
            } finally {
                screen.dispose();
            }
        });
    }

    private void requireMySql() {
        assumeTrue("Enable MySQL tests with -Dtest-sys-prop.payroll.test.mysql=true",
                Boolean.getBoolean("payroll.test.mysql"));
    }

    private void search(JTextField searchBox, String input) {
        searchBox.setText(input);
        KeyEvent released = new KeyEvent(searchBox, KeyEvent.KEY_RELEASED, 0, 0, KeyEvent.VK_ENTER, '\n');
        for (KeyListener listener : searchBox.getKeyListeners()) {
            listener.keyReleased(released);
        }
    }

    private <T> T field(Object object, String name, Class<T> type) {
        try {
            Field field = object.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return type.cast(field.get(object));
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
