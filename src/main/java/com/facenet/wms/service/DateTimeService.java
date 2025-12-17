package com.facenet.wms.service;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Getter
@Service
@AllArgsConstructor
@NoArgsConstructor
public class DateTimeService {
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy").withZone(ZoneOffset.UTC);
    private DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm").withZone(ZoneOffset.UTC);
    private DateTimeFormatter poDateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC);
}
