package org.doral.sportcalendars.webscraper.runner;

import org.doral.sportcalendars.webscraper.model.calendar.Calendar;
import org.doral.sportcalendars.webscraper.model.readme.ReadmeItem;
import org.doral.sportcalendars.webscraper.reducer.CalendarReducer;
import org.doral.sportcalendars.webscraper.runner.exception.WebScraperAppException;
import org.doral.sportcalendars.webscraper.site.BaloncestoHoyWebScraper;
import org.doral.sportcalendars.webscraper.site.FutbolHoyWebScraper;
import org.doral.sportcalendars.webscraper.site.ISiteWebScraper;
import org.doral.sportcalendars.webscraper.site.exception.SiteWebScraperException;
import org.doral.sportcalendars.webscraper.writer.ReadmeWriter;
import org.doral.sportcalendars.webscraper.writer.exception.CalendarWriterException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;

import java.io.IOException;
import java.util.List;

/**
 * @author odoral
 */
@CommandLine.Command
public class WebScraperApp extends AbstractBaseScraperCommand {

    private static final Logger LOGGER = LoggerFactory.getLogger(WebScraperApp.class);

    public static final String FOOTBALL = "football";
    public static final String BASKET = "basket";

    private final CalendarReducer calendarReducer = new CalendarReducer();

    @CommandLine.Option(names = {"-gr", "--generate-readme"}, required = false)
    protected boolean generateReadme;

    public static void main(String[] args) throws SiteWebScraperException, IOException, CalendarWriterException {
        new CommandLine(new WebScraperApp()).execute(args);
    }

    @CommandLine.Command(name = FOOTBALL)
    public List<ReadmeItem> parseFootball() {
        LOGGER.info("Running command football");
        try {
            List<Calendar> calendars = parseAndReduce(new FutbolHoyWebScraper());
            return writeCalendars(FOOTBALL, calendars);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @CommandLine.Command(name = BASKET)
    public List<ReadmeItem> parseBasket() {
        LOGGER.info("Running command basket");
        try {
            List<Calendar> calendars = parseAndReduce(new BaloncestoHoyWebScraper());
            return writeCalendars(BASKET, calendars);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private List<Calendar> parseAndReduce(ISiteWebScraper scraper) throws SiteWebScraperException {
        return calendarReducer.reduce(scraper.parseCalendars());
    }

    @Override
    public void run() {
        try (ReadmeWriter readmeWriter = (generateReadme ? ReadmeWriter.README_WRITER_LOADING_CACHE : ReadmeWriter.NO_README_WRITER_LOADING_CACHE)
                .getUnchecked(projectDirectory)
                .writeCalendars(FOOTBALL, parseFootball())
                .writeCalendars(BASKET, parseBasket())) {
            LOGGER.info("Readme completed.");
        } catch (IOException e) {
            throw new WebScraperAppException(e);
        }
    }

}
