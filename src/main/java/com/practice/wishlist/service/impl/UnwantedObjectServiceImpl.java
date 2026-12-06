package com.practice.wishlist.service.impl;

import com.practice.auth.service.impl.CurrentUserService;
import com.practice.common.exception.ResourceNotFoundException;
import com.practice.user.entity.UserProfile;
import com.practice.wishlist.dto.request.UnwantedObjectCreateRequest;
import com.practice.wishlist.dto.request.UnwantedObjectUpdateRequest;
import com.practice.wishlist.dto.response.UnwantedObjectReadResponse;
import com.practice.wishlist.entity.UnwantedObject;
import com.practice.wishlist.mapper.UnwantedObjectMapper;
import com.practice.wishlist.repository.UnwantedObjectRepository;
import com.practice.wishlist.service.UnwantedObjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UnwantedObjectServiceImpl implements UnwantedObjectService {

    private final UnwantedObjectRepository unwantedObjectRepository;
    private final UnwantedObjectMapper unwantedObjectMapper;
    private final CurrentUserService currentUserService;

    @Override
    public UnwantedObjectReadResponse create(UnwantedObjectCreateRequest request) {
        UserProfile user = currentUserService.getCurrentUser();

        UnwantedObject unwantedObject = unwantedObjectMapper.toEntity(request);
        unwantedObject.setUser(user);
        user.getUnwantedObjects().add(unwantedObject);

        return unwantedObjectMapper.toResponse(
                unwantedObjectRepository.save(unwantedObject)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<UnwantedObjectReadResponse> findAll() {
        UserProfile user = currentUserService.getCurrentUser();

        return unwantedObjectMapper.toResponseList(
                unwantedObjectRepository.findAllByUser_Id(user.getId())
        );
    }

    @Override
    @Transactional(readOnly = true)
    public UnwantedObjectReadResponse findById(UUID id) {
        UserProfile user = currentUserService.getCurrentUser();

        UnwantedObject unwantedObject = getUserUnwantedObject(id, user.getId());

        return unwantedObjectMapper.toResponse(unwantedObject);
    }

    @Override
    public UnwantedObjectReadResponse update(
            UUID id,
            UnwantedObjectUpdateRequest request
    ) {
        UserProfile user = currentUserService.getCurrentUser();

        UnwantedObject unwantedObject = getUserUnwantedObject(id, user.getId());

        unwantedObjectMapper.updateEntity(request, unwantedObject);

        return unwantedObjectMapper.toResponse(
                unwantedObjectRepository.save(unwantedObject)
        );
    }

    @Override
    public void delete(UUID id) {
        UserProfile user = currentUserService.getCurrentUser();

        UnwantedObject unwantedObject = getUserUnwantedObject(id, user.getId());

        user.getUnwantedObjects().removeIf(candidate -> unwantedObject.getId().equals(candidate.getId()));
        unwantedObject.setUser(null);
    }

    private UnwantedObject getUserUnwantedObject(UUID id, UUID userId) {
        return unwantedObjectRepository.findByIdAndUser_Id(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Unwanted object not found"
                ));
    }
}
