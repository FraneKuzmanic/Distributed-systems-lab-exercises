package hr.rassus.humiditymicroservice.repo;

import hr.rassus.humiditymicroservice.domain.HumidityData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HumidityRepo extends JpaRepository<HumidityData, Long> {
}
