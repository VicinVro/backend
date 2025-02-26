package io.backend.demo.controller.location;

import io.backend.demo.model.dto.location.UserLocationUpdatesDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NearbyUsersLocationDTO {
    private List<UserLocationUpdatesDTO> nearbyUsers;
}
