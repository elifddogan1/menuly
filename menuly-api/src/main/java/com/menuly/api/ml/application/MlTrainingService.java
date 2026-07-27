package com.menuly.api.ml.application;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.menuly.api.ml.entity.TenantMlModel;
import com.menuly.api.ml.repository.OrderPredictionRepository;
import com.menuly.api.ml.repository.TenantMlModelRepository;
import com.menuly.api.ml.v1.dto.PredictionDto;
import com.menuly.api.order.entity.OrderPrediction;
import com.menuly.api.tenant.entity.Tenant;
import com.menuly.api.tenant.repository.TenantRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class MlTrainingService {

    private final TenantRepository tenantRepository;
    private final OrderPredictionRepository orderPredictionRepository;
    private final TenantMlModelRepository tenantMlModelRepository;
    private final MlEngineService mlEngineService;

    // Minimum completed orders in 30 days to trigger model training
    private static final int MIN_ORDERS_FOR_TRAINING = 10;

    @Transactional
    public void trainAllModels() {
        log.info("Starting ML Retraining for all active tenants...");
        List<Tenant> tenants = tenantRepository.findByIsDeletedFalse();
        for (Tenant tenant : tenants) {
            try {
                trainModelForTenant(tenant.getId());
            } catch (Exception e) {
                log.error("Failed to retrain model for tenant: {}", tenant.getId(), e);
            }
        }
        log.info("ML Retraining finished.");
    }

    @Transactional
    public void trainModelForTenant(UUID tenantId) {
        log.info("Checking training data for tenant: {}", tenantId);
        OffsetDateTime startDate = OffsetDateTime.now().minusDays(30);
        List<OrderPrediction> completedPredictions = orderPredictionRepository.findCompletedPredictionsForTraining(tenantId, startDate);

        if (completedPredictions.size() < MIN_ORDERS_FOR_TRAINING) {
            log.info("Tenant {} has insufficient training data ({} completed predictions, minimum needed is {}). Skipping training.", 
                    tenantId, completedPredictions.size(), MIN_ORDERS_FOR_TRAINING);
            return;
        }

        log.info("Training model for tenant {} with {} completed predictions.", tenantId, completedPredictions.size());
        
        List<PredictionDto.TrainDataItem> trainData = new ArrayList<>();
        for (OrderPrediction op : completedPredictions) {
            List<Double> featuresList = new ArrayList<>();
            for (double val : op.getFeatures()) {
                featuresList.add(val);
            }
            trainData.add(new PredictionDto.TrainDataItem(featuresList, (double) op.getActualPreparationTime()));
        }

        // Call Python service to train the model
        double[] newTheta = mlEngineService.trainModel(trainData);

        // Save/Update TenantMlModel in database
        TenantMlModel tenantModel = tenantMlModelRepository.findById(tenantId)
                .orElseGet(() -> {
                    TenantMlModel model = new TenantMlModel();
                    model.setTenantId(tenantId);
                    return model;
                });
        tenantModel.setTheta(newTheta);
        tenantMlModelRepository.save(tenantModel);

        log.info("Successfully saved trained model (theta: {}) for tenant: {}", newTheta, tenantId);
    }
}
