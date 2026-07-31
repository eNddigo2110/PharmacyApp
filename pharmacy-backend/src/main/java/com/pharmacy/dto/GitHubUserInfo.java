package com.pharmacy.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

/**
 * DTO for GitHub OAuth2 user information
 * Returned by GitHub API: GET /user
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GitHubUserInfo {
    
    @JsonProperty("id")
    private Long userId;
    
    @JsonProperty("login")
    private String username;
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("email")
    private String email;
    
    @JsonProperty("avatar_url")
    private String avatarUrl;
    
    @JsonProperty("bio")
    private String bio;
    
    @JsonProperty("company")
    private String company;
    
    @JsonProperty("location")
    private String location;
    
    @JsonProperty("public_repos")
    private Integer publicRepos;
    
    @JsonProperty("followers")
    private Integer followers;
    
    @JsonProperty("following")
    private Integer following;
    
    @JsonProperty("created_at")
    private String createdAt;
    
    @JsonProperty("updated_at")
    private String updatedAt;

    /**
     * Get first and last name from GitHub name field
     * GitHub name field contains both names
     */
    public String getFirstName() {
        if (name == null || name.isEmpty()) {
            return username;
        }
        String[] parts = name.split(" ");
        return parts[0];
    }

    public String getLastName() {
        if (name == null || name.isEmpty()) {
            return "";
        }
        String[] parts = name.split(" ");
        return parts.length > 1 ? parts[parts.length - 1] : "";
    }

    /**
     * Get account ID for OAuth linking
     */
    public String getAccountId() {
        return userId != null ? userId.toString() : username;
    }
}
