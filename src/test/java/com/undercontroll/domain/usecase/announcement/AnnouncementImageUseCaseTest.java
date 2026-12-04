package com.undercontroll.domain.usecase.announcement;

import com.undercontroll.application.dto.announcement.AnnouncementImageUpload;
import com.undercontroll.application.dto.announcement.AnnouncementOutput;
import com.undercontroll.application.dto.announcement.CreateAnnouncementCommand;
import com.undercontroll.application.dto.announcement.CreateAnnouncementResult;
import com.undercontroll.application.dto.announcement.GetAnnouncementsResult;
import com.undercontroll.application.dto.announcement.UpdateAnnouncementCommand;
import com.undercontroll.application.dto.announcement.UpdateAnnouncementResult;
import com.undercontroll.application.port.out.MetricsGateway;
import com.undercontroll.application.port.out.NotificationGateway;
import com.undercontroll.application.port.out.ObjectStorageGateway;
import com.undercontroll.application.usecase.announcement.CreateAnnouncementService;
import com.undercontroll.application.usecase.announcement.DeleteAnnouncementService;
import com.undercontroll.application.usecase.announcement.GetAnnouncementsService;
import com.undercontroll.application.usecase.announcement.GetLastAnnouncementService;
import com.undercontroll.application.usecase.announcement.UpdateAnnouncementService;
import com.undercontroll.domain.exception.AnnouncementNotFoundException;
import com.undercontroll.domain.exception.InvalidAnnouncementException;
import com.undercontroll.domain.exception.InvalidUploadException;
import com.undercontroll.domain.model.Announcement;
import com.undercontroll.domain.model.PaginatedResult;
import com.undercontroll.application.dto.announcement.AnnouncementType;
import com.undercontroll.domain.model.event.AnnouncementCreatedEvent;
import com.undercontroll.domain.repository.AnnouncementRepository;
import com.undercontroll.application.dto.storage.PresignedUploadUrl;
import com.undercontroll.domain.model.storage.StorageArea;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AnnouncementImageUseCaseTest {

    private final AnnouncementRepository announcementGateway = mock(AnnouncementRepository.class);
    private final ObjectStorageGateway storageGateway = mock(ObjectStorageGateway.class);

    @Test
    void shouldGenerateKeyAfterCreatingAnnouncementWithImage() {
        NotificationGateway notificationGateway = mock(NotificationGateway.class);
        CreateAnnouncementService useCase = new CreateAnnouncementService(
                announcementGateway,
                notificationGateway,
                mock(MetricsGateway.class),
                storageGateway
        );

        when(announcementGateway.save(any(Announcement.class))).thenAnswer(invocation -> {
            Announcement announcement = invocation.getArgument(0);
            if (announcement.getId() == null) {
                announcement.setId(9);
            }
            announcement.setPublishedAt(LocalDateTime.now());
            announcement.setUpdatedAt(LocalDateTime.now());
            return announcement;
        });
        when(storageGateway.presignUpload(eq(StorageArea.ANNOUNCEMENT_IMAGES), any(String.class), any(String.class), anyLong()))
                .thenAnswer(invocation -> new PresignedUploadUrl("https://s3.example/upload", "PUT", Map.of("Content-Type", invocation.getArgument(2)), invocation.getArgument(1), Instant.now()));

        CreateAnnouncementResult output = useCase.execute(new CreateAnnouncementCommand(
                "Title",
                "Content",
                new AnnouncementImageUpload("cover.png", "image/png", 1024L),
                AnnouncementType.UPDATES
        ), "token");

        assertThat(output.imageUpload()).isNotNull();
        assertThat(output.imageUpload().key()).startsWith("announcements/9/");
        assertThat(output.imageUpload().key()).endsWith(".png");

        ArgumentCaptor<Announcement> announcementCaptor = ArgumentCaptor.forClass(Announcement.class);
        verify(announcementGateway, times(2)).save(announcementCaptor.capture());
        assertThat(announcementCaptor.getAllValues().get(1).getImageKey()).isEqualTo(output.imageUpload().key());
        ArgumentCaptor<AnnouncementCreatedEvent> eventCaptor = ArgumentCaptor.forClass(AnnouncementCreatedEvent.class);
        verify(notificationGateway).handleAnnouncementCreated(eventCaptor.capture());
        assertThat(eventCaptor.getValue().token()).isEqualTo("token");
    }

    @Test
    void shouldNotGenerateUploadUrlWhenCreatingAnnouncementWithoutImage() {
        CreateAnnouncementService useCase = new CreateAnnouncementService(
                announcementGateway,
                mock(NotificationGateway.class),
                mock(MetricsGateway.class),
                storageGateway
        );

        when(announcementGateway.save(any(Announcement.class))).thenAnswer(invocation -> {
            Announcement announcement = invocation.getArgument(0);
            announcement.setId(10);
            return announcement;
        });

        CreateAnnouncementResult output = useCase.execute(new CreateAnnouncementCommand(
                "Title",
                "Content",
                null,
                AnnouncementType.UPDATES
        ), "token");

        assertThat(output.imageUpload()).isNull();
        verify(storageGateway, never()).presignUpload(any(), any(), any(), anyLong());
    }

    @Test
    void shouldGenerateReadUrlOnlyWhenAnnouncementHasKey() {
        GetAnnouncementsService useCase = new GetAnnouncementsService(announcementGateway, storageGateway);

        Announcement withImage = Announcement.builder()
                .id(1)
                .title("With image")
                .content("Content")
                .imageKey("announcements/1/cover.png")
                .type(com.undercontroll.domain.model.announcement.AnnouncementType.UPDATES)
                .build();
        Announcement withoutImage = Announcement.builder()
                .id(2)
                .title("Without image")
                .content("Content")
                .imageKey(" ")
                .type(com.undercontroll.domain.model.announcement.AnnouncementType.HOLIDAY)
                .build();

        when(announcementGateway.findAllPaginated(0, 10, null))
                .thenReturn(new PaginatedResult<>(List.of(withImage, withoutImage), 12L));
        when(storageGateway.presignRead(StorageArea.ANNOUNCEMENT_IMAGES, "announcements/1/cover.png"))
                .thenReturn("https://s3.example/read");

        GetAnnouncementsResult output = useCase.execute(0, 10, null);

        assertThat(output.announcements()).hasSize(2);
        assertThat(output.announcements().get(0).imageUrl()).isEqualTo("https://s3.example/read");
        assertThat(output.announcements().get(1).imageUrl()).isNull();
        assertThat(output.totalPages()).isEqualTo(2);
        verify(storageGateway).presignRead(StorageArea.ANNOUNCEMENT_IMAGES, "announcements/1/cover.png");
    }

    @Test
    void shouldReturnLatestAnnouncementWithReadUrl() {
        GetLastAnnouncementService useCase = new GetLastAnnouncementService(announcementGateway, storageGateway);
        when(announcementGateway.findLastAnnouncement()).thenReturn(Optional.of(Announcement.builder()
                .id(4)
                .title("Feriado")
                .imageKey("announcements/4/a.png")
                .build()));
        when(storageGateway.presignRead(StorageArea.ANNOUNCEMENT_IMAGES, "announcements/4/a.png")).thenReturn("https://s3.example/a");

        Optional<AnnouncementOutput> output = useCase.execute();

        assertThat(output).isPresent();
        assertThat(output.get().title()).isEqualTo("Feriado");
        assertThat(output.get().imageUrl()).isEqualTo("https://s3.example/a");
    }

    @Test
    void shouldClearKeyWhenRemovingAnnouncementImage() {
        UpdateAnnouncementService useCase = new UpdateAnnouncementService(announcementGateway, storageGateway);

        Announcement announcement = Announcement.builder()
                .id(3)
                .title("Title")
                .content("Content")
                .imageKey("announcements/3/cover.png")
                .type(com.undercontroll.domain.model.announcement.AnnouncementType.PROMOTIONS)
                .build();

        when(announcementGateway.findById(3)).thenReturn(Optional.of(announcement));
        when(announcementGateway.save(any(Announcement.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateAnnouncementResult output = useCase.execute(3, new UpdateAnnouncementCommand(
                null,
                null,
                null,
                true,
                null
        ));

        assertThat(output.imageUrl()).isNull();
        assertThat(output.imageUpload()).isNull();
        assertThat(announcement.getImageKey()).isNull();
        verify(storageGateway, never()).presignRead(any(), any());
        verify(storageGateway, never()).presignUpload(any(), any(), any(), anyLong());
    }

    @Test
    void shouldReplaceImageAndFieldsOnUpdate() {
        UpdateAnnouncementService useCase = new UpdateAnnouncementService(announcementGateway, storageGateway);
        Announcement announcement = Announcement.builder().id(5).title("Old").content("Old").type(com.undercontroll.domain.model.announcement.AnnouncementType.UPDATES).build();
        when(announcementGateway.findById(5)).thenReturn(Optional.of(announcement));
        when(announcementGateway.save(any(Announcement.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(storageGateway.presignUpload(eq(StorageArea.ANNOUNCEMENT_IMAGES), any(String.class), any(String.class), anyLong()))
                .thenAnswer(invocation -> new PresignedUploadUrl("https://s3.example/put", "PUT", Map.of("Content-Type", invocation.getArgument(2)), invocation.getArgument(1), Instant.now()));
        when(storageGateway.presignRead(eq(StorageArea.ANNOUNCEMENT_IMAGES), any(String.class))).thenReturn("https://s3.example/get");

        UpdateAnnouncementResult output = useCase.execute(5, new UpdateAnnouncementCommand(
                "New",
                "Body",
                new AnnouncementImageUpload("photo", "image/webp", 10L),
                false,
                AnnouncementType.HOLIDAY
        ));

        assertThat(output.title()).isEqualTo("New");
        assertThat(output.content()).isEqualTo("Body");
        assertThat(output.type()).isEqualTo(AnnouncementType.HOLIDAY);
        assertThat(output.imageUpload().key()).startsWith("announcements/5/").endsWith(".webp");
        assertThat(output.imageUrl()).isEqualTo("https://s3.example/get");
        assertThat(announcement.getImageKey()).isEqualTo(output.imageUpload().key());
    }

    @Test
    void shouldFailUpdateWhenAnnouncementDoesNotExist() {
        UpdateAnnouncementService useCase = new UpdateAnnouncementService(announcementGateway, storageGateway);
        when(announcementGateway.findById(99)).thenReturn(Optional.empty());
        UpdateAnnouncementCommand input = new UpdateAnnouncementCommand("t", null, null, null, null);

        assertThatThrownBy(() -> useCase.execute(99, input)).isInstanceOf(AnnouncementNotFoundException.class);
    }

    @Test
    void shouldRejectUploadAndRemoveImageTogether() {
        UpdateAnnouncementService useCase = new UpdateAnnouncementService(announcementGateway, storageGateway);

        UpdateAnnouncementCommand request = new UpdateAnnouncementCommand(
                null,
                null,
                new AnnouncementImageUpload("cover.png", "image/png", 1024L),
                true,
                null
        );
        assertThatThrownBy(() -> useCase.execute(1, request)).isInstanceOf(InvalidAnnouncementException.class);
    }

    @Test
    void shouldDeleteExistingAnnouncementOrFail() {
        DeleteAnnouncementService useCase = new DeleteAnnouncementService(announcementGateway);
        when(announcementGateway.findById(1)).thenReturn(Optional.of(Announcement.builder().id(1).build()));
        when(announcementGateway.findById(2)).thenReturn(Optional.empty());

        useCase.execute(1);

        verify(announcementGateway).deleteById(1);
        assertThatThrownBy(() -> useCase.execute(2)).isInstanceOf(AnnouncementNotFoundException.class);
    }

    @Test
    void shouldRejectUnsupportedOrOversizedImagesBeforeSaving() {
        CreateAnnouncementService useCase = new CreateAnnouncementService(
                announcementGateway,
                mock(NotificationGateway.class),
                mock(MetricsGateway.class),
                storageGateway
        );

        assertThatThrownBy(() -> useCase.execute(new CreateAnnouncementCommand("T", "C",
                new AnnouncementImageUpload("a.gif", "image/gif", 10L), AnnouncementType.UPDATES), "t"))
                .isInstanceOf(InvalidUploadException.class);
        assertThatThrownBy(() -> useCase.execute(new CreateAnnouncementCommand("T", "C",
                new AnnouncementImageUpload("a.png", "image/png", 6L * 1024 * 1024), AnnouncementType.UPDATES), "t"))
                .isInstanceOf(InvalidUploadException.class);
        verify(announcementGateway, never()).save(any());
    }
}
