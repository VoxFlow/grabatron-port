package com.facebook.android;

/*
 * COMPAT STUB (PLATFORM_ADAPTER, COMPAT_DEBT D4). Stands in for the 2012 Facebook Android SDK class. The game only
 * reads Host.mFacebook and calls isSessionValid(); the port never creates one, so the field stays null.
 */
public class Facebook {
    public boolean isSessionValid() {
        return false;
    }
}
