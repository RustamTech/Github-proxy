package com.atipera.github_proxy;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.support.TestPropertySourceUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ContextConfiguration(initializers = RepoIntegrationTest.WireMockInitializer.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RepoIntegrationTest {

  @LocalServerPort
  private int port;

  private RestTemplate restTemplate;
  private static WireMockServer wireMockServer;

  static class WireMockInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {
    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
      wireMockServer = new WireMockServer(WireMockConfiguration.options().dynamicPort());
      wireMockServer.start();

      TestPropertySourceUtils.addInlinedPropertiesToEnvironment(
              applicationContext,
              "github.api.url=http://localhost:" + wireMockServer.port()
      );
    }
  }

  @AfterAll
  static void stopWireMock() {
    if (wireMockServer != null) {
      wireMockServer.stop();
    }
  }

  @BeforeEach
  void setUp() {
    restTemplate = new RestTemplate();
    configureFor("localhost", wireMockServer.port());
    wireMockServer.resetAll();
  }

  private String getBaseUrl() {
    return "http://localhost:" + port;
  }

  @Test
  @Order(1)
  void shouldReturnOnlyNonForkRepositories() {
    stubFor(get(urlEqualTo("/users/testuser/repos"))
            .willReturn(aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody("""
                    [
                      {
                        "name": "my-project",
                        "owner": { "login": "testuser" },
                        "fork": false
                      },
                      {
                        "name": "forked-project",
                        "owner": { "login": "original-owner" },
                        "fork": true
                      }
                    ]
                    """)));

    stubFor(get(urlEqualTo("/repos/testuser/my-project/branches"))
            .willReturn(aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody("""
                    [
                      {
                        "name": "main",
                        "commit": { "sha": "abc123" }
                      },
                      {
                        "name": "develop",
                        "commit": { "sha": "def456" }
                      }
                    ]
                    """)));

    String url = getBaseUrl() + "/users/testuser/repositories";
    ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody())
            .contains("my-project")
            .contains("testuser")
            .contains("main")
            .contains("abc123")
            .contains("develop")
            .contains("def456")
            .doesNotContain("forked-project");
  }

  @Test
  @Order(2)
  void shouldReturn404WhenUserDoesNotExist() {
    stubFor(get(urlEqualTo("/users/nonexistent/repos"))
            .willReturn(aResponse()
                    .withStatus(404)
                    .withHeader("Content-Type", "application/json")
                    .withBody("{\"message\": \"Not Found\"}")));

    String url = getBaseUrl() + "/users/nonexistent/repositories";
    try {
      restTemplate.getForEntity(url, String.class);
      Assertions.fail("Should throw HttpClientErrorException");
    } catch (HttpClientErrorException e) {
      assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
      assertThat(e.getResponseBodyAsString())
              .contains("\"status\":404")
              .contains("GitHub user 'nonexistent' not found");
    }
  }

  @Test
  @Order(3)
  void shouldReturnEmptyListWhenUserHasOnlyForks() {
    // Given: GitHub zwraca tylko forki
    stubFor(get(urlEqualTo("/users/forkuser/repos"))
            .willReturn(aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody("""
                    [
                      {
                        "name": "fork-1",
                        "owner": { "login": "original1" },
                        "fork": true
                      },
                      {
                        "name": "fork-2",
                        "owner": { "login": "original2" },
                        "fork": true
                      }
                    ]
                    """)));

    String url = getBaseUrl() + "/users/forkuser/repositories";
    ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody()).isEqualTo("[]");
  }

  @Test
  @Order(4)
  void shouldReturnMultipleRepositoriesWithMultipleBranches() {
    stubFor(get(urlEqualTo("/users/poweruser/repos"))
            .willReturn(aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody("""
                    [
                      {
                        "name": "repo-1",
                        "owner": { "login": "poweruser" },
                        "fork": false
                      },
                      {
                        "name": "repo-2",
                        "owner": { "login": "poweruser" },
                        "fork": false
                      }
                    ]
                    """)));

    stubFor(get(urlEqualTo("/repos/poweruser/repo-1/branches"))
            .willReturn(aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody("""
                    [
                      {
                        "name": "main",
                        "commit": { "sha": "sha1" }
                      }
                    ]
                    """)));

    stubFor(get(urlEqualTo("/repos/poweruser/repo-2/branches"))
            .willReturn(aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody("""
                    [
                      {
                        "name": "master",
                        "commit": { "sha": "sha2" }
                      },
                      {
                        "name": "feature",
                        "commit": { "sha": "sha3" }
                      }
                    ]
                    """)));

    String url = getBaseUrl() + "/users/poweruser/repositories";
    ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody())
            .contains("repo-1")
            .contains("repo-2")
            .contains("main", "sha1")
            .contains("master", "sha2")
            .contains("feature", "sha3");
  }
}