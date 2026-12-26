package org.doral.sportcalendars.webscraper.reducer;

import org.doral.sportcalendars.webscraper.model.calendar.Calendar;
import org.doral.sportcalendars.webscraper.model.calendar.Channel;
import org.doral.sportcalendars.webscraper.model.calendar.SportEvent;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CalendarReducerTest {

    private final CalendarReducer reducer = new CalendarReducer();

    @Test
    void mergesDuplicateEventsAndCombinesChannelsWithoutDuplicates() {
        Instant start = Instant.parse("2026-12-26T03:30:00Z");
        SportEvent first = event(start,
                List.of(channel(Channel.Type.PAY_PER_VIEW, "DAZN"),
                        channel(Channel.Type.PAY_PER_VIEW, "NBA League Pass")));
        SportEvent second = event(start,
                List.of(channel(Channel.Type.PAY_PER_VIEW, "DAZN"),
                        channel(Channel.Type.PAY_PER_VIEW, "M+ Vamos"),
                        channel(Channel.Type.PAY_PER_VIEW, "NBA League Pass")));

        Calendar reduced = reducer.reduce(calendar(first, second));

        assertEquals(1, reduced.getEvents().size());
        List<Channel> channels = reduced.getEvents().getFirst().getChannels();
        assertEquals(3, channels.size());
        assertEquals(channels.size(), channels.stream().distinct().count());
        assertTrue(channels.contains(channel(Channel.Type.PAY_PER_VIEW, "DAZN")));
        assertTrue(channels.contains(channel(Channel.Type.PAY_PER_VIEW, "M+ Vamos")));
        assertTrue(channels.contains(channel(Channel.Type.PAY_PER_VIEW, "NBA League Pass")));
    }

    @Test
    void doesNotMergeSameFixtureOnDifferentUtcDays() {
        SportEvent first = event(Instant.parse("2026-12-26T03:30:00Z"), List.of());
        SportEvent second = event(Instant.parse("2026-12-27T03:30:00Z"), List.of());

        Calendar reduced = reducer.reduce(calendar(first, second));

        assertEquals(2, reduced.getEvents().size());
    }

    @Test
    void keepsDisclaimerFromDuplicate() {
        SportEvent first = event(Instant.parse("2026-12-26T03:30:00Z"), List.of());
        SportEvent second = SportEvent.builder()
                .name("NBA - Golden State Warriors - Denver Nuggets")
                .startTimestamp(Date.from(Instant.parse("2026-12-26T03:30:00Z")))
                .teamA("Golden State Warriors")
                .teamB("Denver Nuggets")
                .channels(List.of())
                .disclaimer("Pendiente de confirmar")
                .build();

        Calendar reduced = reducer.reduce(calendar(first, second));

        assertEquals(1, reduced.getEvents().size());
        assertEquals("Pendiente de confirmar", reduced.getEvents().getFirst().getDisclaimer());
    }

    @Test
    void returnsNullDisclaimerWhenNoDuplicateHasDisclaimer() {
        Calendar reduced = reducer.reduce(calendar(
                event(Instant.parse("2026-12-26T03:30:00Z"), List.of())));

        assertNull(reduced.getEvents().getFirst().getDisclaimer());
    }

    private static Calendar calendar(SportEvent... events) {
        return Calendar.builder()
                .name("NBA")
                .sortType(Calendar.SortType.BY_TOURNAMENT)
                .events(new ArrayList<>(List.of(events)))
                .build();
    }

    private static SportEvent event(Instant start, List<Channel> channels) {
        return SportEvent.builder()
                .name("NBA - Golden State Warriors - Denver Nuggets")
                .startTimestamp(Date.from(start))
                .teamA("Golden State Warriors")
                .teamB("Denver Nuggets")
                .channels(channels)
                .build();
    }

    private static Channel channel(Channel.Type type, String name) {
        return Channel.builder()
                .type(type)
                .name(name)
                .build();
    }
}
