package com.menuly.api.ml.v1.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class PredictionDto {

    public record Request(
        @NotBlank 
        @JsonProperty("tenant_id") 
        String tenantId,

        @NotNull 
        List<Double> features
    ) {}

    public record Response(
        @JsonProperty("tenant_id") 
        String tenantId,

        @JsonProperty("predicted_wait_time_minutes") 
        Double predictedWaitTimeMinutes
    ) {}

    public record TrainRequest(
        @JsonProperty("training_data")
        List<TrainDataItem> trainingData
    ) {}

    public record TrainDataItem(
        List<Double> features,
        @JsonProperty("actual_time")
        Double actualTime
    ) {}

    public record TrainResponse(
        List<Double> theta,
        @JsonProperty("sample_size")
        Integer sampleSize
    ) {}
}
