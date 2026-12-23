package ru.urfu.media.service;

import org.springframework.stereotype.Service;
import ru.urfu.media.dto.*;
import ru.urfu.media.model.*;
import ru.urfu.media.repository.ArticleRepository;

@Service
public class ArticleService extends MaterialService<Article, ArticleInput, ArticleResponse> {
    public ArticleService(ArticleRepository repository) {
        super(repository);
    }

    @Override
    protected Article newMaterial() {
        return new Article();
    }

    @Override
    protected void apply(Article entity, ArticleInput input) {
        entity.setTitle(input.title());
        entity.setText(input.text());
        entity.setAuthor(input.author());
        entity.setPublicationDate(input.publicationDate());
    }

    @Override
    protected ArticleResponse response(Article entity) {
        return new ArticleResponse(entity.getId(), entity.getTitle(), entity.getText(), entity.getAuthor(), entity.getPublicationDate());
    }
}
