package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.*;
import com.facenet.wms.service.mapper.*;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.representations.idm.UserRepresentation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class KeycloakService {

    private static final Logger log = LoggerFactory.getLogger(KeycloakService.class);

    @Autowired
    private Keycloak keycloak;

    @Value("${keycloak.app.realm}")
    private String realm;

    public List<String> getUsersInRole(String roleName) {
//        RealmResource realmResource = keycloak.realm(realm);
//        System.err.println(realmResource);
//        System.err.println(realmResource.roles().get(roleName));
//        List<UserRepresentation> usersInRole = realmResource.roles().get(roleName).getUserMembers();
//        usersInRole.forEach(i -> {
//            System.err.println(i);
//        });
//        List<String> users = usersInRole.stream().map(UserRepresentation::getUsername).collect(Collectors.toList());
//        users.forEach(i -> {
//            System.err.println(i);
//        });
//        return users;
//        RealmResource realmResource = keycloak.realm(realm);
//
//        // Lấy danh sách vai trò trong realm
//        List<RoleRepresentation> roles = realmResource.roles().list();
//
//        // Tìm vai trò cụ thể
//        RoleRepresentation roleRepresentation = roles.stream()
//            .filter(role -> role.getName().equals(roleName))
//            .findFirst()
//            .orElseThrow(() -> new RuntimeException("Role not found: " + roleName));
//
//        // Lấy danh sách người dùng trong vai trò
//        RoleResource roleResource = realmResource.roles().get(roleRepresentation.getId());
//        List<UserRepresentation> usersInRole = (List<UserRepresentation>) roleResource.getRoleUserMembers();
//        List<String> users = usersInRole.stream().map(UserRepresentation::getUsername).collect(Collectors.toList());
//        return users;
        RealmResource realmResource = keycloak.realm(realm);
        List<UserRepresentation> usersInRole = realmResource.roles().get(roleName).getUserMembers();
        List<String> users = usersInRole.stream().map(UserRepresentation::getUsername).collect(Collectors.toList());
        return users;
    }


}
