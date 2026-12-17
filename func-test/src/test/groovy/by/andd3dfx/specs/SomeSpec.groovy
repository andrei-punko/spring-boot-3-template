package by.andd3dfx.specs

import by.andd3dfx.configs.ServiceClient
import spock.lang.Specification

class SomeSpec extends Specification {

    def 'Read all articles'() {
        when: 'get all articles'
        def response = ServiceClient.get('/api/v1/articles')

        then: 'server returns 200 code (ok)'
        assert response.status == 200
        and: 'got at least 10 records'
        assert response.json.content.size() >= 10
    }

    def 'Read all articles using pagination'() {
        when: 'request page 4 with size 2 sorted by id (seed data has ids 1–10)'
        def response = ServiceClient.get('/api/v1/articles?size=2&page=4&sort=id,asc')

        then: 'server returns 200 code (ok)'
        assert response.status == 200
        and: 'last page has articles with id 9 and 10 from Flyway seed'
        assert response.json.content.size() == 2
        assert response.json.content*.id == [9L, 10L]
        assert response.json.content[0].title == 'Отечник'
        assert response.json.content[1].title == 'Душеполезные поучения'
    }

    def 'Read particular article'() {
        when: 'get particular article'
        def response = ServiceClient.get('/api/v1/articles/' + id)

        then: 'server returns 200 code (ok)'
        assert response.status == 200
        and: 'got expected article'
        assert response.json.title == title
        assert response.json.summary == summary
        assert response.json.author == author

        where:
        id | title                              | summary                          | author
        1  | 'Игрок'                            | 'Рассказ о страсти игромании'    | 'Федор Достоевский'
        8  | 'Сила Божия и немощь человеческая' | 'Жизнеописание игумена Феодосия' | 'Сергей Нилус'
        9  | 'Отечник'                          | 'Цитаты Святых Отцов'            | 'Игнатий Брянчанинов'
        10 | 'Душеполезные поучения'            | 'Азбука духовной жизни'          | 'Авва Дорофей'
    }

    def 'Create an article'() {
        when: 'create an article'
        def response = ServiceClient.post('/api/v1/articles', [
                title  : 'Some new title',
                summary: 'Bla-bla summary',
                text   : 'BomBiBom',
                author : 'Gogol'
        ])

        then: 'got 201 status'
        assert response.status == 201
        and: 'got created article details in response'
        assert response.json.title == 'Some new title'
        assert response.json.summary == 'Bla-bla summary'
        assert response.json.text == 'BomBiBom'

        cleanup:
        if (response?.json?.id) {
            ServiceClient.delete('/api/v1/articles/' + response.json.id)
        }
    }

    def 'Delete an article'() {
        given: 'a fresh article'
        def createResponse = ServiceClient.post('/api/v1/articles', [
                title  : generateRandomString(10),
                summary: generateRandomString(10),
                text   : 'Weird text',
                author : 'Pushkin Hlopushkin'
        ])
        assert createResponse.status == 201
        def id = createResponse.json.id

        when: 'delete particular article'
        def deleteResponse = ServiceClient.delete('/api/v1/articles/' + id)

        then: 'server returns 204 code'
        assert deleteResponse.status == 204

        and: 'couldn\'t get deleted article by id, got 404 error instead'
        assert ServiceClient.get('/api/v1/articles/' + id).status == 404
    }

    def 'Update an article'() {
        given: 'a fresh article (no dependency on fixed seed id)'
        def createResponse = ServiceClient.post('/api/v1/articles', [
                title  : generateRandomString(12),
                summary: generateRandomString(12),
                text   : 'Body for patch test',
                author : 'FuncTest Author'
        ])
        def id = createResponse.json.id

        when: 'patch title only'
        def newTitle = generateRandomString(10)
        def response = ServiceClient.patch('/api/v1/articles/' + id, [title: newTitle])

        then: 'got 200 status with refreshed dateUpdated'
        assert response.status == 200
        assert response.json.title == newTitle
        assert response.json.dateUpdated != null

        and: 'read back shows new title and the same dateUpdated as the PATCH response'
        def getResponse = ServiceClient.get('/api/v1/articles/' + id)
        assert getResponse.status == 200
        assert getResponse.json.title == newTitle
        assert getResponse.json.dateUpdated == response.json.dateUpdated

        cleanup:
        if (id != null) {
            ServiceClient.delete('/api/v1/articles/' + id)
        }
    }

    private String generateRandomString(int count) {
        UUID.randomUUID().toString().replace('-', '').take(count)
    }
}
