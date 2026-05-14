package cl.duocuc.alumnos.infrastructure.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.*;

import cl.duocuc.alumnos.application.AlumnoService;
import cl.duocuc.alumnos.domain.Alumno;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/comidas")
@Tag(name = "Comidas", description = "Operaciones CRUD y CSV")
public class AlumnoController {

    private final AlumnoService service;

    public AlumnoController(AlumnoService service) {
        this.service = service;
    }

    @Operation(summary = "Listar comidas")
    @GetMapping
    public List<Alumno> listar() {
        return service.listar();
    }

    @Operation(summary = "Crear comida")
    @PostMapping
    public Alumno crear(@RequestBody Alumno a) {
        return service.crear(a);
    }

    @Operation(summary = "Actualizar comida")
    @PutMapping("/{id}")
    public Alumno actualizar(@PathVariable Long id, @RequestBody Alumno a) {
        return service.actualizar(id, a);
    }

    @Operation(summary = "Eliminar comida")
    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }

    @Operation(summary = "Exportar comidas a CSV")
    @GetMapping("/export")
    public String exportar() {
        return service.listar().stream()
                .map(a -> a.getNombre() + "," + a.getPrecio())
                .collect(Collectors.joining("\n"));
    }

    @Operation(summary = "Importar comidas desde CSV")
    @PostMapping("/import")
    public void importar(@RequestBody String csv) {
        java.util.Arrays.stream(csv.split("\n"))
                .map(line -> line.split(","))
                .filter(parts -> parts.length >= 2)
                .map(parts -> new Alumno(null, parts[0], Double.parseDouble(parts[1].trim())))
                .forEach(service::crear);
    }
}
