package com.klu.hastane.repository;

import com.klu.hastane.domain.entity.DoktorCalismaTakvimi;
import com.klu.hastane.domain.enums.CalismaGunu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DoktorCalismaTakvimiRepository extends JpaRepository<DoktorCalismaTakvimi, Long> {

    List<DoktorCalismaTakvimi> findByDoktorIdOrderByIdAsc(Long doktorId);

    Optional<DoktorCalismaTakvimi> findByDoktorIdAndGun(Long doktorId, CalismaGunu gun);
}
