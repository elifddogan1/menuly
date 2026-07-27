package com.menuly.api.ml.repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.menuly.api.order.entity.OrderPrediction;

@Repository
public interface OrderPredictionRepository extends JpaRepository<OrderPrediction, UUID> {

    @Query("SELECT op FROM OrderPrediction op JOIN op.order o " +
           "WHERE o.tenantId = :tenantId " +
           "AND op.actualPreparationTime IS NOT NULL " +
           "AND op.createdAt >= :startDate")
    List<OrderPrediction> findCompletedPredictionsForTraining(
            @Param("tenantId") UUID tenantId,
            @Param("startDate") OffsetDateTime startDate);
}
