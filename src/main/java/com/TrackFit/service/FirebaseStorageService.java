package com.TrackFit.service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Servicio para la carga de imágenes hacia Firebase Storage (implementación alineada con tienda_k).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FirebaseStorageService {

    @Value("${firebase.bucket.name}")
    private String bucketName;

    @Value("${firebase.storage.path}")
    private String storagePath;

    private final Storage storage;

    /**
     * Sube una imagen a Firebase Storage usando un ID numérico (Planes, Actividades, Rutinas).
     */
    public String uploadImage(MultipartFile localFile, String folder, Integer id) throws IOException {
        if (localFile == null || localFile.isEmpty()) {
            return null;
        }
        String fileExtension = obtenerExtension(localFile.getOriginalFilename());
        String fileName = "img" + getFormattedNumber(id != null ? id : 0) + fileExtension;
        return subirArchivoTemporal(localFile, folder, fileName);
    }

    /**
     * Sube una imagen a Firebase Storage usando un identificador de texto (Usuarios / Clientes por cédula).
     */
    public String uploadImage(MultipartFile localFile, String folder, String id) throws IOException {
        if (localFile == null || localFile.isEmpty()) {
            return null;
        }
        String fileExtension = obtenerExtension(localFile.getOriginalFilename());
        String sanitizedId = (id != null && !id.isBlank())
                ? id.trim().replaceAll("[^a-zA-Z0-9_-]", "")
                : String.valueOf(System.currentTimeMillis());
        String fileName = "img" + sanitizedId + "_" + System.currentTimeMillis() + fileExtension;
        return subirArchivoTemporal(localFile, folder, fileName);
    }

    private String subirArchivoTemporal(MultipartFile localFile, String folder, String fileName) throws IOException {
        File tempFile = convertToFile(localFile);
        try {
            return uploadToFirebase(tempFile, folder, fileName);
        } catch (IOException e) {
            log.error("Error de E/S al almacenar la imagen {} en Firebase", fileName, e);
            throw e;
        } catch (RuntimeException e) {
            log.error("Error del SDK de Firebase/Google Cloud al almacenar {} en {}/{}",
                    fileName, bucketName, storagePath + "/" + folder, e);
            throw new IOException("No fue posible almacenar la imagen en Firebase.", e);
        } finally {
            if (tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    private File convertToFile(MultipartFile multipartFile) throws IOException {
        File tempFile = File.createTempFile("upload-", ".tmp");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(multipartFile.getBytes());
        }
        return tempFile;
    }

    private String uploadToFirebase(File file, String folder, String fileName) throws IOException {
        BlobId blobId = BlobId.of(bucketName, storagePath + "/" + folder + "/" + fileName);
        String mimeType = Files.probeContentType(file.toPath());
        BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                .setContentType(mimeType != null ? mimeType : "media")
                .build();

        storage.create(blobInfo, Files.readAllBytes(file.toPath()));
        return storage.signUrl(blobInfo, 1825, TimeUnit.DAYS).toString();
    }

    private String obtenerExtension(String originalName) {
        if (originalName != null && originalName.contains(".")) {
            return originalName.substring(originalName.lastIndexOf("."));
        }
        return "";
    }

    private String getFormattedNumber(long id) {
        return String.format("%014d", id);
    }
}
