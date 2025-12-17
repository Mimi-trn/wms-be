package com.facenet.wms.web.rest;

import com.facenet.wms.service.TeamGroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "api/team-group")
public class TeamGroupResource {

    @Autowired
    TeamGroupService teamGroupService;

    @GetMapping("")
    public ResponseEntity<?> getTeamGroupList() {
        return teamGroupService.getTeamGroupList();
    }
}
