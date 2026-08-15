package com.intelligence.learning.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.intelligence.learning.model.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Component
public class UserDto {

    private Long userId;
    private String name;
    private String emailId;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) // user can write, not read
    private Role role;
    private Boolean enabled;

}
