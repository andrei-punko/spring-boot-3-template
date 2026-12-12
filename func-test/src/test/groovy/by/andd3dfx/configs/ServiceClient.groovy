package by.andd3dfx.configs

import groovy.json.JsonOutput
import groovy.json.JsonSlurper

import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

/**
 * Minimal JSON-over-HTTP client used by the functional tests.
 */
class ServiceClient {

    static final String serviceUrl = System.getenv('SERVICE_URL') ?: 'http://localhost:9080'

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build()
    private static final JsonSlurper slurper = new JsonSlurper()

    static Response get(String path) {
        send(request(path).GET().build())
    }

    static Response post(String path, Object body) {
        send(request(path)
                .header('Content-Type', 'application/json')
                .POST(HttpRequest.BodyPublishers.ofString(JsonOutput.toJson(body)))
                .build())
    }

    static Response patch(String path, Object body) {
        send(request(path)
                .header('Content-Type', 'application/json')
                .method('PATCH', HttpRequest.BodyPublishers.ofString(JsonOutput.toJson(body)))
                .build())
    }

    static Response delete(String path) {
        send(request(path).DELETE().build())
    }

    private static HttpRequest.Builder request(String path) {
        HttpRequest.newBuilder(URI.create(serviceUrl + path))
                .timeout(Duration.ofSeconds(15))
                .header('Accept', 'application/json')
    }

    private static Response send(HttpRequest request) {
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString())
        new Response(response.statusCode(), parse(response.body()))
    }

    private static Object parse(String body) {
        if (!body) {
            return null
        }
        try {
            return slurper.parseText(body)
        } catch (ignored) {
            return body
        }
    }

    static class Response {
        final int status
        final Object json

        Response(int status, Object json) {
            this.status = status
            this.json = json
        }
    }
}
