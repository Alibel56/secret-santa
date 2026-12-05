package com.practice.draw.service;

import com.practice.draw.dto.request.DrawCreateRequest;
import com.practice.draw.dto.response.DrawAssignmentResponse;
import com.practice.draw.dto.response.DrawReadResponse;

import java.util.List;
import java.util.UUID;

public interface DrawService {

    DrawReadResponse createDraw(DrawCreateRequest request);
    List<DrawReadResponse> findGroupDraws(UUID groupId);
    DrawReadResponse findDraw(UUID drawId);
    DrawAssignmentResponse findMyAssignment(UUID drawId);
    void cancelDraw(UUID drawId);
}
