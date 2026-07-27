package com.menuly.api.ml.v1.controller;

import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.menuly.api.ml.application.MlTrainingService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/ml")
@RequiredArgsConstructor
public class MlTrainingController {

    private final MlTrainingService mlTrainingService;

    @PostMapping("/train")
    public ResponseEntity<String> train(@RequestParam(required = false) UUID tenantId) {
        if (tenantId != null) {
            mlTrainingService.trainModelForTenant(tenantId);
            return ResponseEntity.ok("Model training triggered for tenant: " + tenantId);
        } else {
            mlTrainingService.trainAllModels();
            return ResponseEntity.ok("All models training triggered.");
        }
    }
}
