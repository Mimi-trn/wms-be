//package com.facenet.wms.service.kafka;
//
//import org.apache.kafka.clients.admin.AdminClient;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.stereotype.Service;
//
//import java.util.Properties;
//
//@Service
//public class AdminClientService {
//    @Value("${spring.kafka.producer.bootstrap-servers}")
//    private String bootstrap_servers;
//
//    @Bean
//    public AdminClient adminClient() {
//        Properties props = new Properties();
//        props.put("bootstrap.servers", bootstrap_servers);
//        AdminClient adminClient = AdminClient.create(props);
//        return adminClient;
//    }
//}
