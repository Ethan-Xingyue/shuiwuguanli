package com.water.monitor.notification;

public final class NotificationCacheKey {

    private static final String UNREAD_PREFIX = "wm:notice:unread:";
    private static final String DEDUP_PREFIX = "wm:notice:dedup:";

    private NotificationCacheKey() {
    }

    public static String unreadKey(String username) {
        return UNREAD_PREFIX + username;
    }

    public static String dedupKey(String eventId) {
        return DEDUP_PREFIX + eventId;
    }
}
