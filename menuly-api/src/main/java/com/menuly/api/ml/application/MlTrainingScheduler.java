package com.menuly.api.ml.application;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class MlTrainingScheduler {

    private final MlTrainingService mlTrainingService;

    @Scheduled(cron = "0 0 3 * * *")
    public void scheduleModelRetraining() {
        log.info("Running scheduled ML Model Retraining...");
        mlTrainingService.trainAllModels();
    }
}
