package com.netflix.clone.serviceImpl;

import com.netflix.clone.dao.UserRepository;
import com.netflix.clone.dao.VideoRepository;
import com.netflix.clone.dtos.response.MessageResponse;
import com.netflix.clone.dtos.response.PageResponse;
import com.netflix.clone.dtos.response.VideoResponse;
import com.netflix.clone.entities.User;
import com.netflix.clone.entities.Video;
import com.netflix.clone.service.WatchlistService;
import com.netflix.clone.util.PaginationUtils;
import com.netflix.clone.util.ServiceUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class WatchlistServiceImpl implements WatchlistService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private ServiceUtil serviceUtil;

    @Override
    public MessageResponse addToWatchlist(String email, Long videoId) {
        User user = serviceUtil.getUserByEmailOrThrow(email);

        Video video = serviceUtil.getVideoByIdOrThrow(videoId);

         user.addToWatchlist(video);
         userRepository.save(user);
         return new MessageResponse("Video added to watchlist successfully");

    }

    @Override
    public MessageResponse removeFromWatchlist(String email, Long videoId) {
        User user = serviceUtil.getUserByEmailOrThrow(email);

        Video video = serviceUtil.getVideoByIdOrThrow(videoId);

        user.removeFromWatchList(video);
        userRepository.save(user);
        return new MessageResponse("Video removed from watchlist successfully");
    }

    @Override
    public PageResponse<VideoResponse> getWatchlistPaginated(String email, int page, int size, String search) {
        User user = serviceUtil.getUserByEmailOrThrow(email);

        Pageable pageable = PaginationUtils.createPageRequest(page, size);
        Page<Video> videoPage;

        if(search != null && !search.trim().isEmpty()){
            videoPage = userRepository.searchWatchlistByUserId(user.getId(), search.trim(), pageable);
        } else {
            videoPage = userRepository.findWatchlistByUserId(user.getId(), pageable);
        }
        return PaginationUtils.toPageResponse(videoPage, VideoResponse::fromEntity);
    }
}
