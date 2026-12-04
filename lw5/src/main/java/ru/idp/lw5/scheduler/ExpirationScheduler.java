package ru.idp.lw5.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.idp.lw5.service.WarehouseService;

@Component
public class ExpirationScheduler {

    private final WarehouseService service;

    public ExpirationScheduler(WarehouseService service) {
        this.service = service;
    }

    @Scheduled(fixedDelay = 5000)
    public void expireOutdated() {
        service.expireOutdated();
    }
}
