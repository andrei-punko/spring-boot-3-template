package by.andd3dfx.templateapp.persistence.dao;

import by.andd3dfx.templateapp.IntegrationTestInitializer;
import by.andd3dfx.templateapp.persistence.entity.Article;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@ContextConfiguration(initializers = IntegrationTestInitializer.class)
@TestPropertySource(properties = "spring.jpa.hibernate.ddl-auto=validate")
class ArticleRepositoryTest {

    @Autowired
    private ArticleRepository repository;

    private Article entity;
    private Article entity2;
    private Article entity3;

    @BeforeEach
    public void setup() {
        repository.deleteAll();
        entity = buildArticle("Alpha", "HD");
        entity2 = buildArticle("Zulu", "HD");
        entity3 = buildArticle("Alpha", "4K");
        repository.saveAll(Arrays.asList(entity, entity2, entity3));
    }

    @AfterEach
    public void tearDown() {
        repository.deleteAll();
    }

    @Test
    public void findAll() {
        var result = repository.findAll(Pageable.ofSize(10));

        assertThat("Wrong records amount", result.getNumberOfElements(), is(3));
        assertTrue(result.getContent().containsAll(List.of(entity, entity2, entity3)));
    }

    @Test
    public void updateIncrementsVersion() {
        var article = repository.findById(entity.getId()).orElseThrow();
        var versionBefore = article.getVersion();

        article.setTitle("Updated title");
        repository.saveAndFlush(article);

        assertThat(article.getVersion(), is(versionBefore + 1));
    }

    @Test
    public void findAll_withPageNSizeNSorting() {
        var result = repository.findAll(PageRequest.of(0, 2, Sort.by("title", "summary")));

        assertThat("Wrong records amount", result.getNumberOfElements(), is(2));
        var articles = result.getContent();
        assertThat(articles.get(0), is(entity3));
        assertThat(articles.get(1), is(entity));
    }

    private static Article buildArticle(String title, String summary) {
        Article article = new Article();
        article.setTitle(title);
        article.setSummary(summary);
        article.setText("any text");
        article.setAuthor("Some author");
        return article;
    }
}