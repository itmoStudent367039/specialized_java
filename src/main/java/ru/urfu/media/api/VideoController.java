package ru.urfu.media.api;

import org.springframework.web.bind.annotation.*;
import ru.urfu.media.dto.*;
import ru.urfu.media.service.VideoService;

@RestController
@RequestMapping("/api/videos")
public class VideoController extends MaterialController<VideoInput, VideoResponse> {
    public VideoController(VideoService service) {
        super(service);
    }
}
