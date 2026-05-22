package com.healthcare.triage.repository;

import com.healthcare.triage.model.DoctorCache;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface DoctorCacheRepository extends MongoRepository<DoctorCache, String> {
    Optional<DoctorCache> findBySpecialtyAndLatitudeAndLongitude(String specialty, Double latitude, Double longitude);
}
