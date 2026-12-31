package gnms;

/** The signed-in user. Screens use it to check access and to fill "Created By". */
final class Session {

    enum Role {
        ADMIN, GN_OFFICER, CLERK;

        /** Accepts the values stored in users.role, in any letter case. */
        static Role parse(String text) {
            return valueOf(text.trim().toUpperCase(java.util.Locale.ROOT));
        }
    }

    private static int userId;
    private static Role role;

    private Session() {
    }

    static void start(int id, Role signedInRole) {
        userId = id;
        role = signedInRole;
    }

    static void end() {
        userId = 0;
        role = null;
    }

    static int userId() {
        return userId;
    }

    static boolean isClerk() {
        return role == Role.CLERK;
    }

    /** Clerks may only add records. */
    static boolean canEdit() {
        return role == Role.ADMIN || role == Role.GN_OFFICER;
    }

    static void require(Role... allowed) {
        for (Role candidate : allowed) {
            if (candidate == role) {
                return;
            }
        }
        throw new SecurityException("You do not have access to this screen.");
    }
}
