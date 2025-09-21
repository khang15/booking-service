package vn.jitsu.bookingservice.infrastructure.adapter.inbound.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.jitsu.bookingservice.application.facade.TicketFacade;

import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
@Slf4j
public class CleanTicketJob {

    private final TicketFacade ticketFacade;

    ScheduledExecutorService ses = Executors.newSingleThreadScheduledExecutor();

    public void start() {
        log.info("Start clean ticket job ...");

        Runnable job = () -> {
            try {
                ticketFacade.clean();
            } catch (Exception e) {
                log.error(e.getMessage(), e);
            }
        };

        ZoneId zone = ZoneId.systemDefault();
        ZonedDateTime now = ZonedDateTime.now(zone);
        ZonedDateTime next = now.withMinute(0).withSecond(0).withNano(0);
        if (now.getHour() % 2 != 0 || !now.isBefore(next)) {
            next = next.plusHours(1);
            if (next.getHour() % 2 != 0) next = next.plusHours(1);
        }
        long initialDelay = Duration.between(now, next).toMillis();
        long period = Duration.ofHours(2).toMillis();

        ses.scheduleAtFixedRate(job, initialDelay, period, TimeUnit.MILLISECONDS);
    }


    public void stop() {
        ses.close();
    }
}
