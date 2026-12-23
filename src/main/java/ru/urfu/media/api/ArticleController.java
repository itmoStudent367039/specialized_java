package ru.urfu.media.api;

import org.springframework.web.bind.annotation.*;
import ru.urfu.media.dto.*;
import ru.urfu.media.service.ArticleService;

@RestController
@RequestMapping("/api/articles")
public class ArticleController extends MaterialController<ArticleInput, ArticleResponse> {
    public ArticleController(ArticleService service) {
        super(service);
    }
}
