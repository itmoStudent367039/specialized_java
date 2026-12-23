package ru.urfu.media.api;

import org.springframework.web.bind.annotation.*;
import ru.urfu.media.dto.*;
import ru.urfu.media.service.PodcastService;

@RestController
@RequestMapping("/api/podcasts")
public class PodcastController extends MaterialController<PodcastInput, PodcastResponse> {
    public PodcastController(PodcastService service) {
        super(service);
    }
}
