package com.projetolpoo.security;

import com.projetolpoo.business.UserController;
import com.projetolpoo.database.DataBaseConnection;
import com.projetolpoo.database.UserRepository;
import com.projetolpoo.entities.User;
import com.projetolpoo.exception.BusinessException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import static org.junit.jupiter.api.Assertions.*;

class AuthenticationTest {
    @TempDir Path temporary;
    private final UserController controller = UserController.getInstanceUserController();
    @BeforeEach void setup() {
        System.setProperty("julius.db.path", temporary.resolve("julius.db").toString());
        controller.setUserInstance(null);
    }
    @AfterEach void cleanup() {
        controller.setUserInstance(null);
        System.clearProperty("julius.db.path");
    }
    @Test void correctPasswordRequiredAndNoStaleSession() {
        controller.registraUsuario("Demo User", "demo@example.invalid", "Example-Only-31", "Example-Only-31");
        assertThrows(BusinessException.class, () -> controller.confirmaUsuario("demo@example.invalid", "Wrong-Password"));
        assertNull(controller.getUserInstance());
        controller.confirmaUsuario("demo@example.invalid", "Example-Only-31");
        assertEquals("demo@example.invalid", controller.getUserInstance().getEmail());
        assertNull(controller.getUserInstance().getSenha());
        assertThrows(BusinessException.class, () -> controller.confirmaUsuario("missing@example.invalid", "Example-Only-31"));
        assertNull(controller.getUserInstance());
    }
    @Test void storedPasswordIsHashedAndSaltUnique() throws Exception {
        UserRepository repo = new UserRepository();
        repo.insert(new User("Demo One", "one@example.invalid", "Example-Only-31"));
        repo.insert(new User("Demo Two", "two@example.invalid", "Example-Only-31"));
        try (Connection conn = new DataBaseConnection().connect();
             Statement stmt = conn.createStatement();
             ResultSet rows = stmt.executeQuery("SELECT senha FROM user ORDER BY email")) {
            assertTrue(rows.next());
            String first = rows.getString(1);
            assertTrue(rows.next());
            String second = rows.getString(1);
            assertNotEquals(first, second);
            assertNotEquals("Example-Only-31", first);
            assertTrue(PasswordHasher.verify("Example-Only-31", first));
            assertFalse(PasswordHasher.verify("Wrong-Password", second));
        }
    }
    @Test void passwordChangeBoundToAuthenticatedAccount() {
        controller.registraUsuario("Demo User", "demo@example.invalid", "Example-Only-31", "Example-Only-31");
        assertThrows(BusinessException.class, () -> controller.trocaSenhaController("demo@example.invalid", "Changed-Only-32", "Changed-Only-32"));
        controller.confirmaUsuario("demo@example.invalid", "Example-Only-31");
        assertThrows(BusinessException.class, () -> controller.trocaSenhaController("other@example.invalid", "Changed-Only-32", "Changed-Only-32"));
        controller.trocaSenhaController("demo@example.invalid", "Changed-Only-32", "Changed-Only-32");
        assertThrows(BusinessException.class, () -> controller.confirmaUsuario("demo@example.invalid", "Example-Only-31"));
        controller.confirmaUsuario("demo@example.invalid", "Changed-Only-32");
        assertNotNull(controller.getUserInstance());
    }
    @Test void recoveryRequiresVerifiedChallenge() {
        assertThrows(BusinessException.class, () -> controller.recuperaSenhaController("demo@example.invalid", "Changed-Only-32", "Changed-Only-32"));
    }
    @Test void legacyPlaintextNotAccepted() throws Exception {
        try (Connection conn = new DataBaseConnection().connect();
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO user(nome,email,senha) VALUES (?,?,?)")) {
            stmt.setString(1,"Legacy Demo"); stmt.setString(2,"legacy@example.invalid"); stmt.setString(3,"Example-Only-31");
            stmt.executeUpdate();
        }
        assertNull(new UserRepository().authenticate("legacy@example.invalid", "Example-Only-31"));
    }
    @Test void deletingGoalDoesNotAffectAnotherAccount() {
        UserRepository users = new UserRepository();
        users.insert(new User("Demo One", "one@example.invalid", "Example-Only-31"));
        users.insert(new User("Demo Two", "two@example.invalid", "Example-Only-32"));
        com.projetolpoo.database.AccountRepository accounts = new com.projetolpoo.database.AccountRepository();
        com.projetolpoo.entities.Meta goal = new com.projetolpoo.entities.Meta("Demo goal", 100);
        accounts.inserirMeta(goal, "one@example.invalid");
        accounts.inserirMeta(goal, "two@example.invalid");
        accounts.deletarMeta(goal, "one@example.invalid");
        assertEquals(0, accounts.contaMeta("one@example.invalid"));
        assertEquals(1, accounts.contaMeta("two@example.invalid"));
    }
    @Test void freshDatabaseHasAllThreeTablesAndForeignKeys() throws Exception {
        try (Connection conn = new DataBaseConnection().connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT count(*) FROM sqlite_master WHERE type='table' AND name IN ('user','meta','transacao')")) {
            assertTrue(rs.next()); assertEquals(3,rs.getInt(1));
        }
        try (Connection conn = new DataBaseConnection().connect(); Statement stmt = conn.createStatement()) {
            assertThrows(java.sql.SQLException.class, () -> stmt.executeUpdate("INSERT INTO meta(nome,valor_alvo,fk_user_email) VALUES ('demo',1,'absent@example.invalid')"));
        }
    }
}
