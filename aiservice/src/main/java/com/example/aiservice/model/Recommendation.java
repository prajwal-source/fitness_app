package com.example.aiservice.model;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;


@Document(collection="recommendation")
@Data
@Builder
public class Recommendation {
    @Id
    private String Id;
    private String activityId;
    private String userId;
    private String type;
    private String recommendations;
    private List<String> improvement;
    private List<String> suggestions;
    private List<String> safety;
    @CreatedDate
    private LocalDateTime createdAt;
}
