package hr.rassus.temperaturemicroservice.repo;

import hr.rassus.temperaturemicroservice.domain.TemperatureData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TemperatureRepo extends JpaRepository<TemperatureData, Long> {
}
