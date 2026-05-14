package cl.duocuc.alumnos.cucumber;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import com.fasterxml.jackson.databind.ObjectMapper;

import cl.duocuc.alumnos.domain.Alumno;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class AlumnoSteps extends CucumberSpringConfiguration {

    @Autowired private TestRestTemplate restTemplate;

    @Autowired private ObjectMapper objectMapper;

    private ResponseEntity<?> lastResponse;
    private Long lastCreatedId;

    private String baseUrl() {
        return "http://localhost:" + port + "/comidas";
    }

    @Before
    public void limpiarEstado() {
        lastResponse = null;
        lastCreatedId = null;
    }

    @Given("la aplicacion esta en ejecucion")
    public void laAplicacionEstaEnEjecucion() {
        ResponseEntity<String> ping = restTemplate.getForEntity(baseUrl(), String.class);
        assertTrue(ping.getStatusCode().is2xxSuccessful(), "La aplicacion debe estar corriendo");
    }

    @Given("existe una comida con nombre {string} y precio {double}")
    public void existeUnaComida(String nombre, Double precio) {
        Alumno comida = new Alumno(null, nombre, precio);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Alumno> request = new HttpEntity<>(comida, headers);

        ResponseEntity<Alumno> response =
                restTemplate.postForEntity(baseUrl(), request, Alumno.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        lastCreatedId = response.getBody().getId();
    }

    @When("consulto la lista de comidas")
    public void consultoLaListaDeComidas() {
        lastResponse = restTemplate.getForEntity(baseUrl(), List.class);
    }

    @When("creo una comida con nombre {string} y precio {double}")
    public void creoUnaComida(String nombre, Double precio) {
        Alumno comida = new Alumno(null, nombre, precio);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Alumno> request = new HttpEntity<>(comida, headers);

        lastResponse = restTemplate.postForEntity(baseUrl(), request, Alumno.class);
        if (lastResponse.getBody() instanceof Alumno a) {
            lastCreatedId = a.getId();
        }
    }

    @When("actualizo la comida con nombre {string} y precio {double}")
    public void actualizoLaComida(String nombre, Double precio) {
        assertNotNull(lastCreatedId, "Debe existir una comida creada previamente");
        Alumno comida = new Alumno(null, nombre, precio);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Alumno> request = new HttpEntity<>(comida, headers);

        lastResponse =
                restTemplate.exchange(
                        baseUrl() + "/" + lastCreatedId, HttpMethod.PUT, request, Alumno.class);
    }

    @When("elimino la comida creada")
    public void eliminoLaComidaCreada() {
        assertNotNull(lastCreatedId, "Debe existir una comida creada previamente");
        lastResponse =
                restTemplate.exchange(
                        baseUrl() + "/" + lastCreatedId,
                        HttpMethod.DELETE,
                        HttpEntity.EMPTY,
                        Void.class);
    }

    @When("exporto las comidas a CSV")
    public void exportoLasComidasACSV() {
        lastResponse = restTemplate.getForEntity(baseUrl() + "/export", String.class);
    }

    @When("importo el CSV {string}")
    public void importoElCSV(String csv) {
        String csvContent = csv.replace("\\n", "\n");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        HttpEntity<String> request = new HttpEntity<>(csvContent, headers);

        lastResponse = restTemplate.postForEntity(baseUrl() + "/import", request, Void.class);
    }

    @Then("la respuesta tiene codigo {int}")
    public void laRespuestaTieneCodigo(int codigo) {
        assertNotNull(lastResponse, "Debe haber una respuesta");
        assertEquals(codigo, lastResponse.getStatusCode().value());
    }

    @And("la lista de comidas esta vacia")
    public void laListaDeComidasEstaVacia() {
        List<?> body = (List<?>) lastResponse.getBody();
        assertNotNull(body);
        assertTrue(body.isEmpty(), "La lista debe estar vacia");
    }

    @And("la lista contiene al menos {int} comida")
    public void laListaContieneAlMenos(int cantidad) {
        List<?> body = (List<?>) lastResponse.getBody();
        assertNotNull(body);
        assertTrue(
                body.size() >= cantidad,
                "La lista debe tener al menos " + cantidad + " elemento(s)");
    }

    @And("la comida retornada tiene nombre {string} y precio {double}")
    public void laComidaRetornadaTiene(String nombre, Double precio) {
        Alumno comida = objectMapper.convertValue(lastResponse.getBody(), Alumno.class);
        assertNotNull(comida);
        assertEquals(nombre, comida.getNombre());
        assertEquals(precio, comida.getPrecio());
    }

    @And("el CSV contiene {string}")
    public void elCSVContiene(String fragmento) {
        String body = (String) lastResponse.getBody();
        assertNotNull(body);
        assertTrue(
                body.contains(fragmento),
                "El CSV debe contener: " + fragmento + "\nCSV actual: " + body);
    }
}
