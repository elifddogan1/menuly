package com.menuly.api.ml.v1.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.menuly.api.ml.application.MlEngineService;
import com.menuly.api.ml.v1.dto.PredictionDto;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/public/ml")
@RequiredArgsConstructor
public class PublicMlPredictionController {

    private final MlEngineService mlEngineService;

    @PostMapping("/predict")
    public ResponseEntity<PredictionDto.Response> predict(
            @Valid @RequestBody PredictionDto.Request request) {
        PredictionDto.Response response = mlEngineService.getPrediction(request);
        return ResponseEntity.ok(response);
    }
}
