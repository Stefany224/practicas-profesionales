package cl.ipss.practicas.validation;

import cl.ipss.practicas.dto.PracticaForm;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ValidacionesTest {

    private static Validator validator;

    @BeforeAll
    static void preparar() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @ParameterizedTest
    @ValueSource(strings = {"21456789-K", "12345678-5", "76123456-0", "7654321-6"})
    void rutConDigitoCorrectoEsValido(String rut) {
        assertThat(new RutValidator().isValid(rut, null)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"21456789-1", "12345678", "11111111-1", "abc-1", "1234-5"})
    void rutInventadoOMalEscritoNoEsValido(String rut) {
        assertThat(new RutValidator().isValid(rut, null)).isFalse();
    }

    @Test
    void formatosOrdenanRutTelefonoYCorreo() {
        assertThat(Formatos.rut("21.456.789-k")).isEqualTo("21456789-K");
        assertThat(Formatos.telefono("12345678")).isEqualTo("9 1234 5678");
        assertThat(Formatos.telefono("2 2345 6789")).isEqualTo("2 2345 6789");
        assertThat(Formatos.correo("Ana.Perez@Correo.CL")).isEqualTo("ana.perez@correo.cl");
    }

    @ParameterizedTest
    @ValueSource(strings = {"aaaaaaa", "-------", "Ana123", "Ana  María", "111111111"})
    void nombresConSimbolosNumerosORepeticionesSeRechazan(String nombre) {
        PracticaForm form = valido();
        form.getJefeDirecto().setNombre(nombre);
        assertThat(errores(form, "jefeDirecto.nombre")).isNotEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"-----@---.com", "123@gah.cl", "aaaaa@gm.com", "ana@correo", "a..b@x.cl"})
    void correosSinFormaRealSeRechazan(String correo) {
        PracticaForm form = valido();
        form.getEmpresa().setEmail(correo);
        assertThat(errores(form, "empresa.email")).isNotEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"-------------------------", "aaaaaaaaaaaaaaaaaaaaaaaa", "<script>alert(1)</script> hola hola"})
    void descripcionSinPalabrasDeVerdadSeRechaza(String descripcion) {
        PracticaForm form = valido();
        form.setDescripcion(descripcion);
        assertThat(errores(form, "descripcion")).isNotEmpty();
    }

    @Test
    void formularioCompletoYCoherenteNoTieneErrores() {
        assertThat(validator.validate(valido())).isEmpty();
    }

    @Test
    void terminoAntesDelInicioSeRechaza() {
        PracticaForm form = valido();
        form.setFechaTermino(form.getFechaInicio().minusDays(1));
        assertThat(errores(form, "fechaTermino")).isNotEmpty();
    }

    @Test
    void practicaDeMasDeUnAnoSeRechaza() {
        PracticaForm form = valido();
        form.setFechaTermino(form.getFechaInicio().plusMonths(13));
        assertThat(errores(form, "fechaTermino")).isNotEmpty();
    }

    private static Set<ConstraintViolation<PracticaForm>> errores(PracticaForm form, String campo) {
        return Set.copyOf(validator.validate(form).stream()
                .filter(v -> v.getPropertyPath().toString().equals(campo)).toList());
    }

    private static PracticaForm valido() {
        PracticaForm form = new PracticaForm();
        form.setProfesorId(1L);
        form.setFechaInicio(LocalDate.now().plusDays(7));
        form.setFechaTermino(LocalDate.now().plusMonths(3));
        form.setDescripcion("Apoyo en el desarrollo de una aplicación web interna y pruebas.");
        form.getEmpresa().setRut("76.123.456-0");
        form.getEmpresa().setNombre("Comercial Los Andes Ltda.");
        form.getEmpresa().setRubro("Retail");
        form.getEmpresa().setDireccion("Av. Grecia 1200");
        form.getEmpresa().setComuna("Ñuñoa");
        form.getEmpresa().setTelefono("22345678");
        form.getEmpresa().setEmail("rrhh@losandes.cl");
        form.getJefeDirecto().setNombre("Patricia Núñez");
        form.getJefeDirecto().setCargo("Jefa de Administración");
        form.getJefeDirecto().setEmail("pnunez@losandes.cl");
        form.getJefeDirecto().setTelefono("965432109");
        return form;
    }
}
