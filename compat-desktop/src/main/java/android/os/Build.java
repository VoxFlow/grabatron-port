package android.os;

/*
 * COMPAT STUB for non-Android builds only (PLATFORM_ADAPTER, COMPAT_DEBT D3). Excluded from the Android build,
 * where the real android.os.Build is used.
 * The game reads these in one place (FrontEnd): a "GT-I9100 with SDK < 14" firmware-upgrade prompt and two
 * analytics events. The values below make that device check false.
 */
public class Build {
    public static final String DEVICE = "desktop";
    public static final String MANUFACTURER = "desktop";

    public static class VERSION {
        public static final int SDK_INT = 0;
        public static final String SDK = "0";
    }
}
