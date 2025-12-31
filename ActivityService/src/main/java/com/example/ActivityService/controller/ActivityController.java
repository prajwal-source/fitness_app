package com.example.ActivityService.controller;

import com.example.ActivityService.dto.ActivityRequest;
import com.example.ActivityService.dto.ActivityResponse;
import com.example.ActivityService.service.ActivityService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/activities")
public class ActivityController {
    private ActivityService activityService;
    public ActivityController(ActivityService activityService){
        this.activityService=activityService;
    }
    @PostMapping("/add")
    public ResponseEntity<ActivityResponse> trackActivity(@RequestBody ActivityRequest request){
        return ResponseEntity.ok(activityService.tractActivity(request));
    }
    @GetMapping("/getActivity/{id}")
    public ResponseEntity<ActivityResponse> getActivity(@PathVariable String id){
        return ResponseEntity.ok(activityService.getActivity(id));
    }
}
