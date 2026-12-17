package by.andd3dfx.templateapp.persistence.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ArticleTest {

    @Test
    void equalityUsesIdOnly() {
        Article first = Article.builder().id(1L).title("First").build();
        Article sameId = Article.builder().id(1L).title("Different title").build();
        Article otherId = Article.builder().id(2L).title("First").build();

        assertThat(first).isEqualTo(sameId);
        assertThat(first).hasSameHashCodeAs(sameId);
        assertThat(first).isNotEqualTo(otherId);
    }
}
