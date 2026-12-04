package cmart.model;

import cmart.security.Role;
import java.sql.Timestamp;

public class AppUser {

    private int id;
    private String username;
    private String displayName;
    private String passwordHash;
    private String passwordSalt;
    private Role role;
    private boolean active;
    private boolean mustChangePassword;
    private int failedLoginCount;
    private Timestamp lockedUntil;
    private String recoveryCodeHash;
    private String recoveryCodeSalt;
    private String recoveryCodeEnc;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getPasswordSalt() {
        return passwordSalt;
    }

    public void setPasswordSalt(String passwordSalt) {
        this.passwordSalt = passwordSalt;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    public void setMustChangePassword(boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }

    public int getFailedLoginCount() {
        return failedLoginCount;
    }

    public void setFailedLoginCount(int failedLoginCount) {
        this.failedLoginCount = failedLoginCount;
    }

    public Timestamp getLockedUntil() {
        return lockedUntil;
    }

    public void setLockedUntil(Timestamp lockedUntil) {
        this.lockedUntil = lockedUntil;
    }

    public boolean isLockedNow() {
        return lockedUntil != null && lockedUntil.getTime() > System.currentTimeMillis();
    }

    public String getRecoveryCodeHash() {
        return recoveryCodeHash;
    }

    public void setRecoveryCodeHash(String recoveryCodeHash) {
        this.recoveryCodeHash = recoveryCodeHash;
    }

    public String getRecoveryCodeSalt() {
        return recoveryCodeSalt;
    }

    public void setRecoveryCodeSalt(String recoveryCodeSalt) {
        this.recoveryCodeSalt = recoveryCodeSalt;
    }

    public String getRecoveryCodeEnc() {
        return recoveryCodeEnc;
    }

    public void setRecoveryCodeEnc(String recoveryCodeEnc) {
        this.recoveryCodeEnc = recoveryCodeEnc;
    }

    public boolean hasRecoveryCode() {
        return recoveryCodeHash != null && !recoveryCodeHash.trim().isEmpty()
                && recoveryCodeSalt != null && !recoveryCodeSalt.trim().isEmpty();
    }
}
