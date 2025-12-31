package com.example.ActivityService.service;

import com.example.ActivityService.dto.ActivityRequest;
import com.example.ActivityService.dto.ActivityResponse;
import com.example.ActivityService.model.Activity;
import com.example.ActivityService.repository.ActivityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActivityService {

    private final ActivityRepository repository;
    private final UserValidationService userValidationService;
    private final KafkaTemplate<String, Activity> kafkaTemplate;

    @Value("${spring.kafka.topic.name}")
    private String topicName;

    public ActivityResponse tractActivity(ActivityRequest request) {

        boolean isValidUser = userValidationService.validateUser(request.getUserId());
        if (!isValidUser) {
            throw new IllegalArgumentException("Invalid userId: " + request.getUserId());
        }

        Activity activity = Activity.builder()
                .userId(request.getUserId())
                .type(request.getType())
                .duration(request.getDuration())
                .caloriesBurn(request.getCaloriesBurn())
                .startTime(request.getStartTime())
                .additionalMatrics(request.getAdditionalMatrics())
                .build();

        Activity savedActivity = repository.save(activity);

        kafkaTemplate.send(topicName, savedActivity.getUserId(), savedActivity)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Kafka publish failed for activityId={}",
                                savedActivity.getId(), ex);
                    }
                });

        return mapToResponse(savedActivity);
    }

    public ActivityResponse getActivity(String id) {
        Activity activity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Activity not found: " + id));

        ActivityResponse response = new ActivityResponse();
        response.setType(activity.getType());
        response.setDuration(activity.getDuration());
        response.setAdditionalMatrics(activity.getAdditionalMatrics());
        return response;
    }

    private ActivityResponse mapToResponse(Activity activity) {
        ActivityResponse response = new ActivityResponse();
        response.setId(activity.getId());
        response.setUserId(activity.getUserId());
        response.setType(activity.getType());
        response.setDuration(activity.getDuration());
        response.setCaloriesBurn(activity.getCaloriesBurn());
        response.setStartTime(activity.getStartTime());
        response.setCreatedAt(activity.getCreatedAt());
        response.setUpdatedAt(activity.getUpdatedAt());
        response.setAdditionalMatrics(activity.getAdditionalMatrics());
        return response;
    }
}
