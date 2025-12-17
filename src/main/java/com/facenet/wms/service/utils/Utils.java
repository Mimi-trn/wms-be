package com.facenet.wms.service.utils;


import com.nimbusds.jose.shaded.gson.Gson;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Utils {
    public static final Gson gson = new Gson();

    public static <T> List<T> paginate(List<T> items, int page, int pageSize) {
        int fromIndex = page * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, items.size());
        return items.subList(fromIndex, toIndex);
    }
    public static Instant startOfDay(Instant instant){
        ZoneId zoneId = ZoneId.of("Asia/Ho_Chi_Minh");
        LocalDateTime localDateTime = instant.atZone(zoneId).toLocalDateTime();
        LocalDate localDate = localDateTime.toLocalDate();
        LocalDateTime midnight = localDate.atStartOfDay();
        Instant instantAtMidnight = midnight.toInstant(ZoneOffset.UTC);
        return instantAtMidnight;
    }
    public static LocalDate instantToLocalDate(Instant instant){
        ZoneId zoneId = ZoneId.of("Asia/Ho_Chi_Minh");
        LocalDateTime localDateTime = instant.atZone(zoneId).toLocalDateTime();
        LocalDate localDate = localDateTime.toLocalDate();
        return localDate;
    }
    public static Instant endOfDay(Instant instant){
        ZoneId zoneId = ZoneId.of("Asia/Ho_Chi_Minh");
        LocalDateTime localDateTime = instant.atZone(zoneId).toLocalDateTime();
        LocalDate localDate = localDateTime.toLocalDate();
        LocalDateTime endOfDay = localDate.atTime(LocalTime.MAX);
        Instant instantAtEndOfDay = endOfDay.toInstant(ZoneOffset.UTC);
        return instantAtEndOfDay;
    }

    public static Pageable getPageable(int pageNumber, int pageSize) {
        if (pageSize == 0) return Pageable.unpaged();
        return PageRequest.of(pageNumber, pageSize);
    }

    public static String convertToddMMyyyy(Instant instant) {
        if (instant == null) {
            return null;
        }
        return DateTimeFormatter.ofPattern("dd/MM/yyyy").format(LocalDateTime.ofInstant(instant, ZoneOffset.UTC));
    }

    public static LocalDate stringToLocalDate(String input){
        if (StringUtils.isEmpty(input)) return null;
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        ZoneId zoneId = ZoneId.of("Asia/Ho_Chi_Minh");
        return LocalDate.parse(input, dtf);
    }
}
