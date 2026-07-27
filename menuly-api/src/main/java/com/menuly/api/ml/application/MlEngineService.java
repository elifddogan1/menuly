package com.menuly.api.ml.application;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.menuly.api.ml.entity.TenantMlModel;
import com.menuly.api.ml.repository.TenantMlModelRepository;
import com.menuly.api.ml.v1.dto.PredictionDto;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MlEngineService {

    private final RestClient restClient;
    private final TenantMlModelRepository tenantMlModelRepository;

    public MlEngineService(
            @Value("${app.ml-engine-url}") String mlEngineUrl,
            TenantMlModelRepository tenantMlModelRepository) {
        this.restClient = RestClient.builder()
                .baseUrl(mlEngineUrl)
                .build();
        this.tenantMlModelRepository = tenantMlModelRepository;
    }

    public PredictionDto.Response getPrediction(PredictionDto.Request request) {
        try {
            UUID tenantId = UUID.fromString(request.tenantId());
            double prediction = predictWaitTime(tenantId, request.features());
            return new PredictionDto.Response(request.tenantId(), prediction);
        } catch (IllegalArgumentException e) {
            log.error("Invalid UUID format for tenantId: {}", request.tenantId(), e);
            throw new RuntimeException("Geçersiz tenant_id formatı.");
        }
    }

    public double predictWaitTime(UUID tenantId, List<Double> features) {
        // 1. Veritabanından katsayıları oku, bulamazsa default değerleri kullan [5.0, 2.0, 1.0]
        double[] theta = tenantMlModelRepository.findById(tenantId)
                .map(TenantMlModel::getTheta)
                .orElse(new double[]{5.0, 2.0, 1.0});

        List<Double> thetaList = Arrays.stream(theta).boxed().toList();

        try {
            PythonPredictRequest restRequest = new PythonPredictRequest(thetaList, features);
            PythonPredictResponse restResponse = restClient.post()
                    .uri("/predict")
                    .body(restRequest)
                    .retrieve()
                    .body(PythonPredictResponse.class);

            if (restResponse != null && restResponse.predictedWaitTimeMinutes() != null) {
                return restResponse.predictedWaitTimeMinutes();
            }
        } catch (Exception e) {
            // Hata toleransı (Fallback): Python ML servisine erişilemezse Java üzerinde matris çarpımı yap
            log.warn("Python ML Engine prediction request failed for tenant: {}. Falling back to Java calculation.", tenantId, e);
        }

        // Java Fallback Calculation: prediction = theta_0 + theta_1 * x_1 + theta_2 * x_2 + ...
        double prediction = theta[0]; // bias
        for (int i = 0; i < features.size(); i++) {
            if (i + 1 < theta.length) {
                prediction += theta[i + 1] * features.get(i);
            }
        }
        return Math.max(0.0, prediction);
    }

    public double[] trainModel(List<PredictionDto.TrainDataItem> trainingData) {
        try {
            PredictionDto.TrainRequest restRequest = new PredictionDto.TrainRequest(trainingData);
            PredictionDto.TrainResponse restResponse = restClient.post()
                    .uri("/train")
                    .body(restRequest)
                    .retrieve()
                    .body(PredictionDto.TrainResponse.class);

            if (restResponse != null && restResponse.theta() != null) {
                return restResponse.theta().stream().mapToDouble(Double::doubleValue).toArray();
            }
        } catch (Exception e) {
            log.error("ML Engine training request failed.", e);
            throw new RuntimeException("Model eğitimi sırasında hata oluştu: " + e.getMessage());
        }
        throw new RuntimeException("Model eğitiminden boş cevap alındı.");
    }

    private record PythonPredictRequest(List<Double> theta, List<Double> features) {}
    private record PythonPredictResponse(@JsonProperty("predicted_wait_time_minutes") Double predictedWaitTimeMinutes) {}
}
