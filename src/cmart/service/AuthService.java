package cmart.service;

import cmart.config.SettingKeys;
import cmart.dao.SettingDao;
import cmart.dao.UserDao;
import cmart.model.AppUser;
import cmart.security.PasswordHasher;
import cmart.security.PasswordPolicy;
import cmart.security.RecoveryCodeCipher;
import cmart.security.Role;
import cmart.security.SessionContext;
import cmart.util.Validation;
import java.sql.SQLException;
import java.sql.Timestamp;

/**
 * Authentication, bootstrap accounts, lockout, self-service password change,
 * and per-user recovery code reset.
 */
public class AuthService {

    public static final String BOOTSTRAP_SUPER = "super";
    public static final String BOOTSTRAP_OWNER = "owner";
    public static final String BOOTSTRAP_CASHIER = "cashier";
    public static final String BOOTSTRAP_STORE = "store";

    private static final String BOOTSTRAP_VERSION = "4";
    private static final int MAX_FAILED_LOGINS = 5;
    private static final long LOCK_MINUTES = 15L;

    private final UserDao userDao = new UserDao();
    private final SettingDao settingDao = new SettingDao();
    private final AuditService auditService = new AuditService();

    /**
     * Ensures the four role demo accounts exist and can sign in:
     * super/super123, owner/owner123, cashier/cashier123, store/store123.
     */
    public void ensureBootstrapAdmin() throws SQLException {
        String installed = settingDao.findValue(SettingKeys.BOOTSTRAP_USERS_VERSION);
        boolean reseeding = !BOOTSTRAP_VERSION.equals(installed);

        ensureAccount(BOOTSTRAP_SUPER, "CMart Support", Role.SUPER_ADMIN, "super123", reseeding);
        ensureAccount(BOOTSTRAP_OWNER, "Store Owner", Role.STORE_OWNER, "owner123", reseeding);
        ensureAccount(BOOTSTRAP_CASHIER, "Front Cashier", Role.CASHIER, "cashier123", reseeding);
        ensureAccount(BOOTSTRAP_STORE, "Store Keeper", Role.STORE_KEEPER, "store123", reseeding);

        AppUser legacyAdmin = userDao.findByUsername("admin");
        if (legacyAdmin != null && legacyAdmin.getRole() != Role.STORE_OWNER
                && legacyAdmin.getRole() != Role.SUPER_ADMIN) {
            userDao.updateProfile(legacyAdmin.getId(), legacyAdmin.getDisplayName(), Role.STORE_OWNER, true);
        }

        if (reseeding) {
            settingDao.upsert(SettingKeys.BOOTSTRAP_USERS_VERSION, BOOTSTRAP_VERSION);
        }
    }

    private void ensureAccount(String username, String displayName, Role role, String plainPassword,
            boolean resetPasswordIfExists) throws SQLException {
        AppUser existing = userDao.findByUsername(username);
        if (existing == null) {
            insertUser(username, displayName, role, plainPassword, false);
            return;
        }
        if (existing.getRole() != role || !existing.isActive()) {
            userDao.updateProfile(existing.getId(), displayName, role, true);
        }
        if (resetPasswordIfExists) {
            PasswordHasher.HashResult hash = PasswordHasher.hash(plainPassword.toCharArray());
            userDao.updatePassword(existing.getId(), hash.getHashHex(), hash.getSaltHex(), false);
        }
    }

    private void insertUser(String username, String displayName, Role role, String plainPassword,
            boolean mustChange) throws SQLException {
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setDisplayName(displayName);
        user.setRole(role);
        user.setActive(true);
        user.setMustChangePassword(mustChange);
        PasswordHasher.HashResult hash = PasswordHasher.hash(plainPassword.toCharArray());
        user.setPasswordSalt(hash.getSaltHex());
        user.setPasswordHash(hash.getHashHex());
        userDao.insert(user);
    }

    /**
     * @return signed-in user, or null if credentials are invalid
     * @throws IllegalStateException when the account is temporarily locked
     */
    public AppUser login(String username, char[] password) throws SQLException {
        if (Validation.isBlank(username) || password == null || password.length == 0) {
            return null;
        }
        String userKey = username.trim();
        AppUser user = userDao.findByUsername(userKey);
        if (user == null || !user.isActive()) {
            auditService.record(AuditService.LOGIN_FAIL, userKey, "Unknown user or inactive");
            return null;
        }
        if (isMaintenanceModeOn() && user.getRole() != Role.SUPER_ADMIN) {
            auditService.record(AuditService.LOGIN_FAIL, userKey, "Blocked by maintenance mode");
            throw new IllegalStateException(
                    "System is in maintenance mode. Only Super Admin can sign in right now.");
        }
        if (user.isLockedNow()) {
            long mins = Math.max(1L, (user.getLockedUntil().getTime() - System.currentTimeMillis() + 59999L) / 60000L);
            auditService.record(AuditService.LOGIN_LOCKED, userKey, "Attempt while locked");
            throw new IllegalStateException("Account locked after failed attempts. Try again in about "
                    + mins + " minute(s).");
        }
        boolean ok = PasswordHasher.matches(password, user.getPasswordSalt(), user.getPasswordHash());
        if (!ok) {
            registerFailedLogin(user);
            return null;
        }
        userDao.clearLoginFailures(user.getId());
        user.setPasswordHash(null);
        user.setPasswordSalt(null);
        user.setRecoveryCodeHash(null);
        user.setRecoveryCodeSalt(null);
        user.setRecoveryCodeEnc(null);
        user.setFailedLoginCount(0);
        user.setLockedUntil(null);
        SessionContext.signIn(user);
        auditService.record(AuditService.LOGIN_OK, userKey,
                "Signed in as " + user.getRole().name() + " @ " + workstationName());
        return user;
    }

    private boolean isMaintenanceModeOn() {
        try {
            String value = settingDao.findValue(SettingKeys.MAINTENANCE_MODE);
            return value != null && Boolean.parseBoolean(value.trim());
        } catch (SQLException e) {
            return false;
        }
    }

    private static String workstationName() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "unknown-pc";
        }
    }

    private void registerFailedLogin(AppUser user) throws SQLException {
        int fails = user.getFailedLoginCount() + 1;
        Timestamp lockedUntil = null;
        String detail = "Failed attempt " + fails + "/" + MAX_FAILED_LOGINS;
        if (fails >= MAX_FAILED_LOGINS) {
            lockedUntil = new Timestamp(System.currentTimeMillis() + LOCK_MINUTES * 60L * 1000L);
            fails = 0;
            detail = "Locked for " + LOCK_MINUTES + " minutes after " + MAX_FAILED_LOGINS + " failures";
            auditService.record(AuditService.LOGIN_LOCKED, user.getUsername(), detail);
        } else {
            auditService.record(AuditService.LOGIN_FAIL, user.getUsername(), detail);
        }
        userDao.recordLoginFailure(user.getId(), fails, lockedUntil);
    }

    public void logout() {
        AppUser user = SessionContext.currentUser();
        if (user != null) {
            auditService.record(AuditService.LOGOUT, user.getUsername(), "Signed out");
        }
        SessionContext.signOut();
    }

    public void changeOwnPassword(char[] currentPassword, char[] newPassword) throws SQLException {
        AppUser sessionUser = SessionContext.currentUser();
        if (sessionUser == null) {
            throw new SecurityException("Sign in required.");
        }
        PasswordPolicy.validate(sessionUser.getUsername(), newPassword);
        if (currentPassword == null || currentPassword.length == 0) {
            throw new IllegalArgumentException("Current password is required.");
        }
        AppUser stored = userDao.findById(sessionUser.getId());
        if (stored == null) {
            throw new IllegalArgumentException("User not found.");
        }
        if (!PasswordHasher.matches(currentPassword, stored.getPasswordSalt(), stored.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        if (PasswordHasher.matches(newPassword, stored.getPasswordSalt(), stored.getPasswordHash())) {
            throw new IllegalArgumentException("New password must be different from the current password.");
        }
        PasswordHasher.HashResult hash = PasswordHasher.hash(newPassword);
        userDao.updatePassword(sessionUser.getId(), hash.getHashHex(), hash.getSaltHex(), false);
        sessionUser.setMustChangePassword(false);
        auditService.record(AuditService.PASSWORD_CHANGE, sessionUser.getUsername(), "Self-service password change");
    }

    public void completeForcedPasswordChange(char[] currentPassword, char[] newPassword) throws SQLException {
        changeOwnPassword(currentPassword, newPassword);
    }

    public boolean hasOwnRecoveryCode() throws SQLException {
        AppUser sessionUser = requireSignedIn();
        AppUser stored = userDao.findById(sessionUser.getId());
        return stored != null && stored.hasRecoveryCode();
    }

    public int countUsersWithRecoveryCode() throws SQLException {
        return userDao.countWithRecoveryCode();
    }

    /**
     * Saves the signed-in user's recovery code (hash for reset + encrypted copy for later view).
     */
    public void setOwnRecoveryCode(char[] currentPassword, char[] recoveryCode) throws SQLException {
        AppUser sessionUser = requireSignedIn();
        PasswordPolicy.validateRecoveryCode(recoveryCode);
        AppUser stored = requireStoredUser(sessionUser.getId());
        verifyCurrentPassword(stored, currentPassword);
        PasswordHasher.HashResult hash = PasswordHasher.hash(recoveryCode);
        String enc = RecoveryCodeCipher.encrypt(recoveryCode);
        userDao.updateRecoveryCode(sessionUser.getId(), hash.getHashHex(), hash.getSaltHex(), enc);
        auditService.record(AuditService.RECOVERY_PIN_SET, sessionUser.getUsername(),
                "Personal recovery code updated");
    }

    /**
     * Returns the signed-in user's recovery code after password confirmation.
     */
    public String viewOwnRecoveryCode(char[] currentPassword) throws SQLException {
        AppUser sessionUser = requireSignedIn();
        AppUser stored = requireStoredUser(sessionUser.getId());
        verifyCurrentPassword(stored, currentPassword);
        if (!stored.hasRecoveryCode()) {
            throw new IllegalArgumentException("No recovery code set yet. Save one first.");
        }
        if (Validation.isBlank(stored.getRecoveryCodeEnc())) {
            throw new IllegalArgumentException(
                    "This recovery code cannot be shown. Set a new code to view it later.");
        }
        return RecoveryCodeCipher.decrypt(stored.getRecoveryCodeEnc());
    }

    public void clearOwnRecoveryCode(char[] currentPassword) throws SQLException {
        AppUser sessionUser = requireSignedIn();
        AppUser stored = requireStoredUser(sessionUser.getId());
        verifyCurrentPassword(stored, currentPassword);
        userDao.updateRecoveryCode(sessionUser.getId(), null, null, null);
        auditService.record(AuditService.RECOVERY_PIN_SET, sessionUser.getUsername(),
                "Personal recovery code cleared");
    }

    /**
     * Forgot-password using that user's own recovery code (any role).
     */
    public void resetPasswordWithRecoveryCode(String username, char[] recoveryCode, char[] newPassword)
            throws SQLException {
        if (Validation.isBlank(username)) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (recoveryCode == null || recoveryCode.length == 0) {
            throw new IllegalArgumentException("Recovery code is required.");
        }
        PasswordPolicy.validate(username.trim(), newPassword);
        AppUser user = userDao.findByUsername(username.trim());
        if (user == null || !user.isActive()) {
            throw new IllegalArgumentException("User not found or inactive.");
        }
        if (!user.hasRecoveryCode()) {
            throw new IllegalArgumentException(
                    "No recovery code for this user. Sign in and set one under Recovery, or ask Owner to reset in Users.");
        }
        if (!PasswordHasher.matches(recoveryCode, user.getRecoveryCodeSalt(), user.getRecoveryCodeHash())) {
            throw new IllegalArgumentException("Recovery code is incorrect.");
        }
        PasswordHasher.HashResult newHash = PasswordHasher.hash(newPassword);
        userDao.updatePassword(user.getId(), newHash.getHashHex(), newHash.getSaltHex(), false);
        auditService.record(AuditService.PASSWORD_RESET, user.getUsername(), "Reset via personal recovery code");
    }

    private AppUser requireSignedIn() {
        AppUser sessionUser = SessionContext.currentUser();
        if (sessionUser == null) {
            throw new SecurityException("Sign in required.");
        }
        return sessionUser;
    }

    private AppUser requireStoredUser(int userId) throws SQLException {
        AppUser stored = userDao.findById(userId);
        if (stored == null) {
            throw new IllegalArgumentException("User not found.");
        }
        return stored;
    }

    private void verifyCurrentPassword(AppUser stored, char[] currentPassword) {
        if (currentPassword == null || currentPassword.length == 0) {
            throw new IllegalArgumentException("Current password is required.");
        }
        if (!PasswordHasher.matches(currentPassword, stored.getPasswordSalt(), stored.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
    }
}
