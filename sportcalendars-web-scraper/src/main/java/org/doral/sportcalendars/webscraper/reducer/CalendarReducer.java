package org.doral.sportcalendars.webscraper.reducer;

import org.doral.sportcalendars.webscraper.model.calendar.Calendar;
import org.doral.sportcalendars.webscraper.model.calendar.Channel;
import org.doral.sportcalendars.webscraper.model.calendar.SportEvent;
import org.doral.sportcalendars.webscraper.model.calendar.SportEventIdentity;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Merges duplicate sport events and combines their channels before writing calendars.
 */
public class CalendarReducer {

    public List<Calendar> reduce(List<Calendar> calendars) {
        if (calendars == null) {
            return new ArrayList<>();
        }
        return calendars.stream()
                .map(this::reduce)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public Calendar reduce(Calendar calendar) {
        Map<String, SportEvent> eventsByIdentity = new LinkedHashMap<>();
        List<SportEvent> events = calendar.getEvents() != null ? calendar.getEvents() : List.of();
        for (SportEvent event : events) {
            eventsByIdentity.merge(SportEventIdentity.key(event), event, CalendarReducer::merge);
        }
        return Calendar.builder()
                .name(calendar.getName())
                .sortType(calendar.getSortType())
                .events(new ArrayList<>(eventsByIdentity.values()))
                .build();
    }

    private static SportEvent merge(SportEvent first, SportEvent second) {
        return SportEvent.builder()
                .startTimestamp(earlier(first.getStartTimestamp(), second.getStartTimestamp()))
                .name(first.getName())
                .teamA(first.getTeamA())
                .teamB(first.getTeamB())
                .channels(mergeChannels(first.getChannels(), second.getChannels()))
                .disclaimer(mergeDisclaimers(first.getDisclaimer(), second.getDisclaimer()))
                .build();
    }

    private static List<Channel> mergeChannels(List<Channel> first, List<Channel> second) {
        Set<Channel> channels = new LinkedHashSet<>();
        if (first != null) {
            channels.addAll(first);
        }
        if (second != null) {
            channels.addAll(second);
        }
        return new ArrayList<>(channels);
    }

    private static String mergeDisclaimers(String first, String second) {
        Set<String> disclaimers = new LinkedHashSet<>();
        if (first != null) {
            disclaimers.add(first);
        }
        if (second != null) {
            disclaimers.add(second);
        }
        return disclaimers.isEmpty() ? null : String.join("\n", disclaimers);
    }

    private static Date earlier(Date first, Date second) {
        if (first == null) {
            return second;
        }
        if (second == null) {
            return first;
        }
        return first.before(second) ? first : second;
    }
}
