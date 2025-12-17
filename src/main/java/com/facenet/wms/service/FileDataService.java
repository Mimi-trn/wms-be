package com.facenet.wms.service;

import com.facenet.wms.domain.FileDataEntity;
import com.facenet.wms.repository.FileDataRepository;
import com.facenet.wms.service.dto.FileDataDTO;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.FileDataMapper;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.facenet.wms.service.utils.Constants;
import com.facenet.wms.service.utils.Message;
import org.apache.commons.compress.utils.FileNameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.ResourceUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileDataService {

    private static final Logger logger = LoggerFactory.getLogger(FileDataService.class);

    @Autowired
    private FileDataRepository fileDataRepository;

    @Autowired
    private FileDataMapper fileDataMapper;
    @Value("${file.path}")
    private String localDir;

    private static final String[] LIST_EXTENSION = { "doc", "docx", "xlsx", "xls", "pdf", "jpg", "jpeg", "png" };

//    @Autowired
//    public FileDataService() {
//        this.fileStorageLocation = Paths.get(localDir).toAbsolutePath().normalize();
////        try {
////            Files.createDirectories(this.fileStorageLocation);
////        } catch (Exception ex) {
////            throw new CustomException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not create the directory where the uploaded files will be stored.");
////        }
//    }

    public void uploadMultipleFile(String importRequestCode, List<MultipartFile> listFile, Integer type) throws IOException {
        Path fileStorageLocation = Paths.get(localDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(fileStorageLocation);
        } catch (Exception ex) {
            throw new CustomException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not create the directory where the uploaded files will be stored.");
        }
        File folder = new File(new File("").getAbsolutePath() + "/files/" + importRequestCode);
        if (!folder.exists()) {
            if (!folder.mkdirs()) {
                for (MultipartFile file : listFile) {
                    String originalFileName = file.getOriginalFilename();
                    String fileExtension = FileNameUtils.getExtension(originalFileName);
                    String filePath = new File("").getAbsolutePath() +
                    "/files/" +
                    importRequestCode +
                    "/" +
                    originalFileName;
                    if (!file.isEmpty() && Arrays.stream(LIST_EXTENSION).toList().contains(fileExtension)) {
                        file.transferTo(new File(filePath));
                        fileDataRepository.save(new FileDataEntity(importRequestCode, originalFileName, fileExtension, filePath, type));
                    }
                }
                return;
            }
        }
        for (MultipartFile file : listFile) {
            System.out.println((double) file.getSize() / 1024);
            String originalFileName = file.getOriginalFilename();
            String fileExtension = FileNameUtils.getExtension(originalFileName);
            String filePath = new File("").getAbsolutePath() + "/files/" + importRequestCode + "/" + originalFileName;
            if (!file.isEmpty() && Arrays.stream(LIST_EXTENSION).toList().contains(fileExtension)) {
                file.transferTo(new File(filePath));
                fileDataRepository.save(new FileDataEntity(importRequestCode, originalFileName, fileExtension, filePath, type));
            }
        }
    }

    public void uploadMultipleFileGrnCode(String noteCode, List<MultipartFile> listFile, Integer type) throws IOException {
        Path fileStorageLocation = Paths.get(localDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(fileStorageLocation);
        } catch (Exception ex) {
            throw new CustomException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not create the directory where the uploaded files will be stored.");
        }
        File folder = new File(new File("").getAbsolutePath() + "/files/" + noteCode);
        if (!folder.exists()) {
            if (!folder.mkdirs()) {
                for (MultipartFile file : listFile) {
                    String originalFileName = file.getOriginalFilename();
                    String fileExtension = FileNameUtils.getExtension(originalFileName);
                    String filePath = new File("").getAbsolutePath() +
                        "/files/" +
                        noteCode +
                        "/" +
                        originalFileName;
                    if (!file.isEmpty() && Arrays.stream(LIST_EXTENSION).toList().contains(fileExtension)) {
                        file.transferTo(new File(filePath));
                        FileDataEntity fileDataEntity = FileDataEntity.builder()
                            .noteCode(noteCode)
                            .fileName(originalFileName)
                            .fileType(fileExtension)
                            .filePath(filePath)
                            .type(type)
                            .isActive(true)
                            .build();
                        fileDataRepository.save(fileDataEntity);
                    }
                }
                return;
            }
        }
        for (MultipartFile file : listFile) {
            System.out.println((double) file.getSize() / 1024);
            String originalFileName = file.getOriginalFilename();
            String fileExtension = FileNameUtils.getExtension(originalFileName);
            String filePath = new File("").getAbsolutePath() + "/files/" + noteCode + "/" + originalFileName;
            if (!file.isEmpty() && Arrays.stream(LIST_EXTENSION).toList().contains(fileExtension)) {
                file.transferTo(new File(filePath));
                FileDataEntity fileDataEntity = FileDataEntity.builder()
                    .noteCode(noteCode)
                    .fileName(originalFileName)
                    .fileType(fileExtension)
                    .filePath(filePath)
                    .type(Constants.FILE_TYPE_REPORT)
                    .isActive(true)
                    .build();
                fileDataRepository.save(fileDataEntity);
            }
        }
    }

    public ResponseEntity<?> uploadFile(String importRequestCode, MultipartFile file) {
        Path fileStorageLocation = Paths.get(localDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(fileStorageLocation);
        } catch (Exception ex) {
            throw new CustomException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not create the directory where the uploaded files will be stored.");
        }
        try {
            String originalFileName = file.getOriginalFilename();
            File folder = new File(new File("").getAbsolutePath() + "/files/" + importRequestCode);
            String fileExtension = FileNameUtils.getExtension(originalFileName);
            String filePath = new File("").getAbsolutePath() + "/files/" + importRequestCode + "/" + originalFileName;
            if (file.isEmpty()) {
                return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new CommonResponse<>().isOk(false).message("File upload is invalid"));
            }
            if (!Arrays.stream(LIST_EXTENSION).toList().contains(fileExtension)) {
                return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new CommonResponse<>().isOk(false).message("Invalid extension file"));
            }
            if (!folder.exists()) {
                if (folder.mkdir()) {
                    file.transferTo(new File(filePath));
                    fileDataRepository.save(new FileDataEntity(importRequestCode, originalFileName, fileExtension, filePath));
                    return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.FILE.UPLOAD_SUCCESS));
                }
            }
            file.transferTo(new File(filePath));
            fileDataRepository.save(new FileDataEntity(importRequestCode, originalFileName, fileExtension, filePath));
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success(Message.FILE.UPLOAD_SUCCESS));
        } catch (Exception e) {
            logger.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
        }
    }

    public ResponseEntity<?> downloadFile(Integer fileId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            Optional<FileDataEntity> fileDataEntity = fileDataRepository.findById(fileId);
            if (fileDataEntity.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message("Invalid file id"));
            }
            File file = ResourceUtils.getFile(fileDataEntity.get().getFilePath());
            if (!file.exists()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new CommonResponse<>().isOk(false).message(Message.FILE.NOT_EXISTS));
            }
            Path path = Paths.get(file.getAbsolutePath());
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + "\"");
            headers.add("Cache-Control", "no-cache, no-store, must-revalidate");
            headers.add("Pragma", "no-cache");
            headers.add("Expires", "0");
            ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(path));
            return ResponseEntity
                .status(HttpStatus.OK)
                .headers(headers)
                .contentLength(file.length())
                .contentType(MediaType.parseMediaType("application/octet-stream"))
                .body(resource);
        } catch (Exception e) {
            logger.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
        }
    }

    public ResponseEntity<?> deleteFile(Integer fileId) {
        try {
            Optional<FileDataEntity> fileDataEntity = fileDataRepository.findById(fileId);
            if (fileDataEntity.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message("Invalid file id"));
            }
            File file = ResourceUtils.getFile(fileDataEntity.get().getFilePath());
            if (!file.exists()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new CommonResponse<>().isOk(false).message("Not found file"));
            }
            fileDataEntity.ifPresent(fileEntity -> {
                fileEntity.setIsActive(false);
            });
            return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Delete file successfully"));
        } catch (Exception e) {
            logger.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
        }
    }

    public ResponseEntity<?> getListFileByImportRequest(String code,Integer type) {
        if (code == null) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new CommonResponse<>().isOk(false).message("Invalid import request code"));
        }
        List<FileDataEntity> list = fileDataRepository.findByImportRequestCodeAndTypeAndIsActiveTrue(code, type);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new CommonResponse<>().success("Get file successfully").data(fileDataMapper.toDto(list)));
    }

    public ResponseEntity<?> getListFileByNoteCode(String code, Integer type) {
        if (code == null) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new CommonResponse<>().isOk(false).message("Mã phiếu không được để trống"));
        }
        List<FileDataEntity> list = fileDataRepository.findByNoteCodeAndTypeAndIsActiveTrue(code, type);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new CommonResponse<>().success("Get file successfully").data(fileDataMapper.toDto(list)));
    }

//    private String formatFileSize(Long size) {
//        DecimalFormat dec = new DecimalFormat("0.00");
//        String result;
//        if (size < 1024) {
//            result = size.toString().concat("B");
//        } else if (size < (1024 * 1024) && size > 1024) {
//            dec.format((double) size/1024);
//        }
//    }

    public ResponseEntity<?> getListFileByIqcRequestQMS(String code) {
        if (StringUtils.isEmpty(code)) {
            throw new CustomException(HttpStatus.BAD_REQUEST, "must.not.empty", "ImportRequestCode");
        }
        List<FileDataEntity> list = fileDataRepository.findByImportRequestCodeAndTypeAndIsActiveTrue(code, Constants.FILE_TYPE_OTHER);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new CommonResponse<>().success("Get file successfully").data(fileDataMapper.toDto(list)));
    }

    public ResponseEntity<?> downloadFileQms(Integer fileId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            FileDataEntity fileDataEntity = fileDataRepository.findByIdAndIsActiveTrue(fileId);
            if (fileDataEntity == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new CommonResponse<>().isOk(false).message("Invalid file id"));
            }
            File file = ResourceUtils.getFile(fileDataEntity.getFilePath());
            if (!file.exists()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new CommonResponse<>().isOk(false).message(Message.FILE.NOT_EXISTS));
            }
            Path path = Paths.get(file.getAbsolutePath());
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + "\"");
            headers.add("Cache-Control", "no-cache, no-store, must-revalidate");
            headers.add("Pragma", "no-cache");
            headers.add("Expires", "0");
//            ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(path));

            FileDataDTO fileDataDTO = fileDataMapper.toDto(fileDataEntity);
            fileDataDTO.setFileData(Files.readAllBytes(path));
            return ResponseEntity
                .status(HttpStatus.OK)
                .headers(headers)
                .contentLength(file.length())
                .contentType(MediaType.parseMediaType("application/octet-stream"))
                .body(new CommonResponse<>().success().data(fileDataDTO));
//                .body(fileDataDTO);
        } catch (Exception e) {
            logger.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new CommonResponse<>().isOk(false).message(e.getMessage()));
        }
    }

    public void deleteMultipleFileImportRequestCode(String importRequestCode, Integer type) {
        try {
            List<FileDataEntity> fileDataEntityList = fileDataRepository.findByImportRequestCodeAndTypeAndIsActiveTrue(importRequestCode, type);
            if (!fileDataEntityList.isEmpty()) {
                fileDataEntityList.forEach(fileDataEntity -> fileDataEntity.setIsActive(false));
            }
            fileDataRepository.saveAll(fileDataEntityList);
        } catch (Exception e) {
            logger.error(e.getMessage());
            throw new CustomException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
}
