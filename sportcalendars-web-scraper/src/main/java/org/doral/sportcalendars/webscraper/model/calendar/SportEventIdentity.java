package org.doral.sportcalendars.webscraper.model.calendar;

import java.nio.charset.StandardCharsets;
import java.time.ZoneOffset;
import java.util.UUID;

/**
 * Stable identity of a sport event shared by UID generation and duplicate reduction.
 */
public final class SportEventIdentity {

    private SportEventIdentity() {
    }

    public static String key(SportEvent sportEvent) {
        return String.join("|",
                normalized(sportEvent.getName()),
                sportEvent.getStartTimestamp().toInstant()
                        .atZone(ZoneOffset.UTC)
                        .toLocalDate()
                        .toString(),
                normalized(sportEvent.getTeamA()),
                normalized(sportEvent.getTeamB()));
    }

    public static UUID uid(SportEvent sportEvent) {
        return UUID.nameUUIDFromBytes(key(sportEvent).getBytes(StandardCharsets.UTF_8));
    }

    private static String normalized(String value) {
        return value == null ? "" : value.trim();
    }
}
