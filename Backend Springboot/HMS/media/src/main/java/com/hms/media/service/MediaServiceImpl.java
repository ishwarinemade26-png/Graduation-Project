package com.hms.media.service;

import java.io.IOException;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.hms.media.dto.MediaFileDTO;
import com.hms.media.entity.MediaFile;
import com.hms.media.entity.Storage;
import com.hms.media.repositoty.MediaFileRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MediaServiceImpl implements MediaService{
    private final MediaFileRepository mediaFileRepository;

    @Override
    public MediaFileDTO storeFile(MultipartFile file) throws IOException {
        try {
            MediaFile mediaFile = MediaFile.builder()
                    .name(file.getOriginalFilename())
                    .type(file.getContentType())
                    .size(file.getSize())
                    .data(file.getBytes())
                    .storage(Storage.DB)
                    .build();

            MediaFile savedFile = mediaFileRepository.save(mediaFile);

            return MediaFileDTO.builder()
                    .id(savedFile.getId())
                    .name(savedFile.getName())
                    .type(savedFile.getType())
                    .size(savedFile.getSize())
                    .build();

        } catch (IOException e) {
            throw new IOException("Failed to read file bytes", e);
        } catch (Exception e) {
            throw new IOException("Failed to store file: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<MediaFile> getFile(Long id) {
        return mediaFileRepository.findById(id);
    }

    
}
