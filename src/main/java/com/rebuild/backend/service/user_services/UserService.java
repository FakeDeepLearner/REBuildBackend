package com.rebuild.backend.service.user_services;

import com.rebuild.backend.model.dtos.user_dtos.ProfileSensitiveInformationDTO;
import com.rebuild.backend.model.dtos.user_dtos.UsernameSearchResultDTO;
import com.rebuild.backend.model.entities.user_entities.User;
import com.rebuild.backend.model.responses.user_responses.UserProfileResponse;
import com.rebuild.backend.model.responses.user_responses.UsernameSearchResponse;
import com.rebuild.backend.repository.user_repositories.UserRepository;
import com.rebuild.backend.utils.StringUtil;
import com.rebuild.backend.utils.exceptions.ApiException;
import com.rebuild.backend.utils.exceptions.NotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    public UserProfileResponse loadSelfProfile(User user)
    {
        return new UserProfileResponse(
                new ProfileSensitiveInformationDTO(user.getImageUrl(),
                        user.getEmail(), user.getForumUsername(),
                        user.getName(),
                        user.getLocation()),
                user.getBiography()
        );
    }

    private ProfileSensitiveInformationDTO decideSensitiveInfo(User user)
    {
        boolean sensitiveInfoVisibility = user.getPrivateInfoVisible();
        if (sensitiveInfoVisibility)
        {
            return new ProfileSensitiveInformationDTO(user.getImageUrl(),
                    user.getEmail(), user.getForumUsername(),
                    user.getName(),
                    user.getLocation());
        }

        return new ProfileSensitiveInformationDTO(null,
                StringUtil.maskString(user.getEmail()), user.getForumUsername(),
                StringUtil.maskString(user.getName()),
                StringUtil.maskString(user.getLocation()));
    }


    public UserProfileResponse loadOtherUserProfile(User otherUser)
    {
        ProfileSensitiveInformationDTO sensitiveInformationDTO = decideSensitiveInfo(otherUser);

        return new UserProfileResponse(sensitiveInformationDTO, otherUser.getBiography());
    }

    public UserProfileResponse loadUserProfile(User user, UUID clickedUserId)
    {

        if (clickedUserId.equals(user.getId()))
        {
            return loadSelfProfile(user);
        }

        User foundUser = userRepository.findById(clickedUserId).orElseThrow(() ->
                new NotFoundException("User with this id is not found"));


        return loadOtherUserProfile(foundUser);
    }

    public boolean changeProfilePrivacySettings(User user, boolean hidePrivateInfo)
    {
       user.setPrivateInfoVisible(hidePrivateInfo);

       User savedUser = userRepository.save(user);
       return savedUser.getPrivateInfoVisible();
    }

    public String updateUserLocation(User user, String newLocation)
    {
        if (newLocation.isBlank())
        {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Location may not be blank");
        }

        user.setLocation(newLocation);

        User savedUser = userRepository.save(user);
        return savedUser.getLocation();
    }

    public String updateUserBiography(User user, String newBiography)
    {
        if (newBiography.isBlank())
        {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Biography may not be blank");
        }

        user.setBiography(newBiography);

        User savedUser = userRepository.save(user);
        return savedUser.getBiography();
    }

    public UsernameSearchResponse getUsernameSearchResults(String username,
                                                           int pageNumber)
    {
        if (pageNumber < 0)
        {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Page number must be greater than or equal to zero");
        }
        PageRequest request = PageRequest.of(pageNumber, 10);
        Slice<User> foundUsers = userRepository.findBySimilarUsername(username, request);
        List<UsernameSearchResultDTO> searchResultDTOS =
                foundUsers.stream()
                        .map(user ->
                                new UsernameSearchResultDTO(user.getId(), user.getForumUsername())).
                        toList();
        return new UsernameSearchResponse(searchResultDTOS, foundUsers.getNumber(), foundUsers.hasNext());
    }
}
