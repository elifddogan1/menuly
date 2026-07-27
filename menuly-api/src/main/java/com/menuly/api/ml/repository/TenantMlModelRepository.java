package com.menuly.api.ml.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.menuly.api.ml.entity.TenantMlModel;

@Repository
public interface TenantMlModelRepository extends JpaRepository<TenantMlModel, UUID> {
}
