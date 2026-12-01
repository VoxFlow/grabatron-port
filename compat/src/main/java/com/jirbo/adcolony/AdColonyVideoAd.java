package com.jirbo.adcolony;

/*
 * COMPAT STUB (PLATFORM_ADAPTER, COMPAT_DEBT D4). Stands in for the AdColony SDK class the game calls from
 * IAPScreen to show a rewarded video. The ad service is gone; the call does nothing and no reward callback fires.
 */
public class AdColonyVideoAd {
    public boolean showV4VC(AdColonyVideoListener listener, boolean showPopup) {
        return false;
    }
}
