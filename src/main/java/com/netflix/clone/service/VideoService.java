package com.netflix.clone.service;

import com.netflix.clone.dtos.request.VideoRequest;
import com.netflix.clone.dtos.response.MessageResponse;
import com.netflix.clone.dtos.response.PageResponse;
import com.netflix.clone.dtos.response.VideoResponse;
import com.netflix.clone.dtos.response.VideoStatsResponse;
import jakarta.validation.Valid;

import java.util.List;

public interface VideoService {
    MessageResponse createVideoByAdmin( VideoRequest videoRequest);

    PageResponse<VideoResponse> getAlladminVideos(int page, int size, String search);

    MessageResponse updateVideoByAdmin(int id, @Valid VideoRequest videoRequest);

    MessageResponse deleteVideoByAdmin(Long id);

    MessageResponse toggleVideoPublishedStatusByAdmin(Long id, boolean value);

    VideoStatsResponse getAdminStats();

    PageResponse<VideoResponse> getPublishedVideos(int page, int size, String search, String email);

    List<VideoResponse> getFeaturedVideos();
}
