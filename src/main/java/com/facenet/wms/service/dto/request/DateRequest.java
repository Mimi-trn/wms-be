package com.facenet.wms.service.dto.request;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder
public class DateRequest {
    private Instant startAt;
    private Instant endAt;
}
