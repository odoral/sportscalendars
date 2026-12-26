package org.doral.sportcalendars.webscraper.writer;

import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.property.Uid;
import org.doral.sportcalendars.webscraper.model.calendar.Calendar;
import org.doral.sportcalendars.webscraper.model.calendar.Channel;
import org.doral.sportcalendars.webscraper.model.calendar.SportEvent;
import org.doral.sportcalendars.webscraper.reducer.CalendarReducer;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author odoral
 */
class ICal4jWriterTest {

    private final ICal4jWriter writer = new ICal4jWriter();

    @Test
    void uidIsSameWhenOnlyHourChangesOnSameUtcDay() {
        VEvent morning = writer.toVEvent(eventAt("2026-11-23T09:00:00Z"));
        VEvent evening = writer.toVEvent(eventAt("2026-11-23T21:00:00Z"));

        assertEquals(uid(morning), uid(evening));
    }

    @Test
    void uidChangesWhenDayChanges() {
        VEvent firstDay = writer.toVEvent(eventAt("2026-11-23T09:00:00Z"));
        VEvent nextDay = writer.toVEvent(eventAt("2026-11-24T09:00:00Z"));

        assertNotEquals(uid(firstDay), uid(nextDay));
    }

    @Test
    void uidStillNormalizesNameAndTeams() {
        Instant start = Instant.parse("2026-11-23T09:00:00Z");
        VEvent untrimmed = writer.toVEvent(event("  Partido  ", start, " Equipo A ", null));
        VEvent normalized = writer.toVEvent(event("Partido", start, "Equipo A", ""));

        assertEquals(uid(untrimmed), uid(normalized));
    }

    @Test
    void writesOneEventWithMergedChannelsAfterReduction() throws Exception {
        Instant start = Instant.parse("2026-12-26T03:30:00Z");
        SportEvent first = eventWithChannels(start,
                List.of(channel("DAZN"), channel("NBA League Pass")));
        SportEvent second = eventWithChannels(start,
                List.of(channel("DAZN"), channel("M+ Vamos"), channel("NBA League Pass")));
        Calendar calendar = Calendar.builder()
                .name("NBA")
                .sortType(Calendar.SortType.BY_TOURNAMENT)
                .events(new ArrayList<>(List.of(first, second)))
                .build();
        Calendar reduced = new CalendarReducer().reduce(calendar);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        writer.write(output, "test", reduced);
        String ics = output.toString(StandardCharsets.UTF_8);

        assertEquals(1, countOccurrences(ics, "BEGIN:VEVENT"));
        assertEquals(1, countOccurrences(ics, "UID:"));
        assertEquals(1, countOccurrences(ics, "- PPV: DAZN"));
        assertEquals(1, countOccurrences(ics, "- PPV: M+ Vamos"));
        assertEquals(1, countOccurrences(ics, "- PPV: NBA League Pass"));
        assertTrue(ics.contains("DESCRIPTION:- PPV: DAZN\\n- PPV: M+ Vamos\\n- PPV: NBA League Pass"));
    }

    private static SportEvent eventAt(String instant) {
        return event("Partido", Instant.parse(instant), "Equipo A", "Equipo B");
    }

    private static SportEvent event(String name, Instant start, String teamA, String teamB) {
        return SportEvent.builder()
                .name(name)
                .startTimestamp(Date.from(start))
                .teamA(teamA)
                .teamB(teamB)
                .channels(Collections.emptyList())
                .build();
    }

    private static String uid(VEvent vEvent) {
        return ((Uid) vEvent.getRequiredProperty("UID")).getValue();
    }

    private static SportEvent eventWithChannels(Instant start, List<Channel> channels) {
        return SportEvent.builder()
                .name("NBA - Golden State Warriors - Denver Nuggets")
                .startTimestamp(Date.from(start))
                .teamA("Golden State Warriors")
                .teamB("Denver Nuggets")
                .channels(channels)
                .build();
    }

    private static Channel channel(String name) {
        return Channel.builder()
                .type(Channel.Type.PAY_PER_VIEW)
                .name(name)
                .build();
    }

    private static int countOccurrences(String text, String value) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(value, index)) >= 0) {
            count++;
            index += value.length();
        }
        return count;
    }
}
