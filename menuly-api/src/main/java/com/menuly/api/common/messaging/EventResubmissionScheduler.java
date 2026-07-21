package com.menuly.api.common.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.modulith.events.IncompleteEventPublications;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventResubmissionScheduler {

    private final IncompleteEventPublications incompletePublications;

    /**
     * Her 30 saniyede bir çalışarak 1 dakikadan uzun süredir tamamlanmamış (yani 
     * gönderimi başarısız olmuş veya yarıda kalmış) olay yayınlarını bulup 
     * tekrar göndermeyi dener.
     */
    @Scheduled(fixedDelay = 30000)
    public void resubmitStuckEvents() {
        log.debug("Checking for incomplete event publications to resubmit...");
        incompletePublications.resubmitIncompletePublicationsOlderThan(Duration.ofMinutes(1));
    }
}
