package com.rebuild.backend.model.responses.user_responses;

import com.rebuild.backend.model.dtos.user_dtos.ProfileSensitiveInformationDTO;

public record UserProfileResponse(ProfileSensitiveInformationDTO sensitiveInformationDTO,
                                  String biography) {
}
