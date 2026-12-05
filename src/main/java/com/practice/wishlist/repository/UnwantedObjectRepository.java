package com.practice.wishlist.repository;

import com.practice.wishlist.entity.UnwantedObject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UnwantedObjectRepository extends JpaRepository<UnwantedObject, UUID> {

    List<UnwantedObject> findAllByUser_Id(UUID userId);

    Optional<UnwantedObject> findByIdAndUser_Id(UUID id, UUID userId);

    boolean existsByIdAndUser_Id(UUID id, UUID userId);
}
