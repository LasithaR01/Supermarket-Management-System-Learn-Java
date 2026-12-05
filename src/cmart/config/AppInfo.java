package cmart.config;

/**
 * App identity for Super Admin health cards.
 */
public final class AppInfo {

    public static final String APP_NAME = "CMart Smart POS";
    public static final String APP_VERSION = "1.7.1-desktop-w3-p6stubs";
    public static final String SCHEMA_LABEL = "pos + auth/security/audit/monitor/store-ops/w3 + p6-stubs";
    /** Bumped when SchemaMigrator adds ops features (restore, ACL, maintenance). */
    public static final String SCHEMA_VERSION = "8";

    private AppInfo() {
    }
}
