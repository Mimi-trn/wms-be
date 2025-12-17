package com.facenet.wms.service;

import com.facenet.wms.domain.TeamGroupEntity;
import com.facenet.wms.repository.TeamGroupRepository;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.mapper.TeamGroupMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@Transactional
public class TeamGroupService {

    private final Logger log = LoggerFactory.getLogger(TeamGroupService.class);

    @Autowired
    private TeamGroupRepository teamGroupRepository;

    @Autowired
    private TeamGroupMapper teamGroupMapper;

    public ResponseEntity<?> getTeamGroupList() {
        List<TeamGroupEntity> teamGroupEntities = teamGroupRepository.findAllByIsActiveIsTrue();
        return ResponseEntity.status(HttpStatus.OK)
            .body(new CommonResponse<>().success().data(teamGroupMapper.toDto(teamGroupEntities)));
    }
}
