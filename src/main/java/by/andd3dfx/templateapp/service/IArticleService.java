package by.andd3dfx.templateapp.service;

import by.andd3dfx.templateapp.dto.ArticleDto;
import by.andd3dfx.templateapp.dto.ArticleUpdateDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IArticleService {

    ArticleDto create(ArticleDto articleDto);

    ArticleDto read(Long id);

    ArticleDto update(Long id, ArticleUpdateDto articleUpdateDto);

    void delete(Long id);

    Page<ArticleDto> getAll(Pageable pageable);
}
