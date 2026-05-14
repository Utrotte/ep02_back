package cl.duocuc.alumnos.contract;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import cl.duocuc.alumnos.application.AlumnoService;
import cl.duocuc.alumnos.domain.Alumno;
import cl.duocuc.alumnos.infrastructure.controller.AlumnoController;
import io.restassured.module.mockmvc.RestAssuredMockMvc;

public abstract class AlumnoContractBase {

    @Mock private AlumnoService service;

    @InjectMocks private AlumnoController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        when(service.listar()).thenReturn(List.of());

        when(service.crear(any(Alumno.class))).thenReturn(new Alumno(1L, "Pizza Margherita", 8990.0));

        RestAssuredMockMvc.standaloneSetup(controller);
    }
}
