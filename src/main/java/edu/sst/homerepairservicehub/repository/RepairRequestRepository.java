package edu.sst.homerepairservicehub.repository;

import edu.sst.homerepairservicehub.entity.RepairRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RepairRequestRepository extends JpaRepository<RepairRequest, Long> {
    List<RepairRequest> findByOwner_Id(Long ownerId);

    @Query("select distinct e from RepairRequest e join e.tags t where lower(t) = lower(:tag)")
    List<RepairRequest> findDistinctByTag(@Param("tag") String tag);
}
