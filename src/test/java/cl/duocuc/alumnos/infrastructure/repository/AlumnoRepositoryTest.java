package cl.duocuc.alumnos.infrastructure.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import cl.duocuc.alumnos.infrastructure.entity.AlumnoEntity;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class AlumnoRepositoryTest {

    @Autowired private TestEntityManager em;

    @Autowired private AlumnoRepository repo;

    @Test
    void save_persisteYRetornaConId() {
        AlumnoEntity comida = new AlumnoEntity(null, "Pizza Margherita", 8990.0);

        AlumnoEntity saved = repo.save(comida);

        assertNotNull(saved.getId());
        assertEquals("Pizza Margherita", saved.getNombre());
        assertEquals(8990.0, saved.getPrecio());
    }

    @Test
    void findAll_retornaListaConTodasLasComidas() {
        em.persist(new AlumnoEntity(null, "Hamburguesa", 6990.0));
        em.persist(new AlumnoEntity(null, "Sushi Roll", 12990.0));
        em.flush();

        List<AlumnoEntity> result = repo.findAll();

        assertTrue(result.size() >= 2);
    }

    @Test
    void findById_retornaComidaCuandoExiste() {
        AlumnoEntity saved = em.persist(new AlumnoEntity(null, "Tacos", 5990.0));
        em.flush();

        Optional<AlumnoEntity> result = repo.findById(saved.getId());

        assertTrue(result.isPresent());
        assertEquals("Tacos", result.get().getNombre());
    }

    @Test
    void findById_retornaVacioCuandoNoExiste() {
        Optional<AlumnoEntity> result = repo.findById(999L);

        assertFalse(result.isPresent());
    }

    @Test
    void deleteById_eliminaLaComida() {
        AlumnoEntity saved = em.persist(new AlumnoEntity(null, "Empanadas", 3990.0));
        em.flush();
        Long id = saved.getId();

        repo.deleteById(id);
        em.flush();

        Optional<AlumnoEntity> result = repo.findById(id);
        assertFalse(result.isPresent());
    }

    @Test
    void save_actualizaNombreExistente() {
        AlumnoEntity saved = em.persist(new AlumnoEntity(null, "Ceviche", 11990.0));
        em.flush();

        saved.setNombre("Ceviche Premium");
        repo.save(saved);
        em.flush();
        em.clear();

        AlumnoEntity updated = repo.findById(saved.getId()).orElseThrow();
        assertEquals("Ceviche Premium", updated.getNombre());
    }
}
