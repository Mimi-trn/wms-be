package com.facenet.wms.service;

import com.facenet.wms.repository.LocationItemTransferRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LocationItemTransferService {

    @Autowired
    private LocationItemTransferRepository locationItemTransferRepository;
}
