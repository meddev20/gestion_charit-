package com.charity.app.service;

import com.charity.app.model.MediaDocument;
import com.charity.app.model.enums.MediaType;
import com.charity.app.repository.MediaDocumentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MediaServiceTest {

    @TempDir Path uploads;
    @Mock MediaDocumentRepository repository;
    @InjectMocks MediaService service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "uploadDir", uploads.toString());
    }

    @Test
    void storesImageOnDisk() throws IOException {
        when(repository.save(any(MediaDocument.class))).thenAnswer(i -> i.getArgument(0));

        MediaDocument saved = service.uploadMedia(3L,
                new MockMultipartFile("file", "photo.png", "image/png", new byte[]{1, 2, 3}));

        assertThat(saved.getType()).isEqualTo(MediaType.IMAGE);
        assertThat(uploads.resolve(saved.getUrl())).hasBinaryContent(new byte[]{1, 2, 3});
    }

    @Test
    void refusesUnexpectedFileType() {
        assertThatThrownBy(() -> service.uploadMedia(3L,
                new MockMultipartFile("file", "virus.exe", "application/octet-stream", new byte[]{1})))
                .hasMessageContaining("Invalid file type");
    }

    @Test
    void refusesEmptyFile() {
        assertThatThrownBy(() -> service.uploadMedia(3L,
                new MockMultipartFile("file", "vide.png", "image/png", new byte[0])))
                .hasMessage("File is empty");
    }
}
