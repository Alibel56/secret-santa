package com.practice.draw.repository;

import com.practice.draw.entity.Draw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DrawRepository extends JpaRepository<Draw, UUID> {

    // Все розыгрыши группы
    List<Draw> findAllByGroup_IdOrderByCreatedAtDesc(UUID groupId);

    // Поиск розыгрыша, принадлежащего группе текущего владельца
    Optional<Draw> findByIdAndGroup_Owner_Id(UUID drawId, UUID ownerId);
}