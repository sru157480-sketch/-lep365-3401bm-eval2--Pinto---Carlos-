import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Pruebas {
    private static int ejecutadas = 0;
    private static int fallidas = 0;

    public static void main(String[] args) {
        Biblioteca biblioteca = Datos.biblioteca();
        Reportes reportes = new Reportes(biblioteca.getMateriales(), biblioteca.getPrestamos());

        ejecutar("porTipoYAño filtra por tipo y rango, y ordena por titulo",
                () -> probarPorTipoYAño(reportes));
        ejecutar("topAutores cuenta, ordena y desempata por autor",
                () -> probarTopAutores(reportes));
        ejecutar("promedioPaginasPorDecada agrupa y promedia",
                () -> probarPromedioPorDecada(reportes));
        ejecutar("resumenDisponibilidad distingue estados",
                () -> probarResumenDisponibilidad(reportes));
        ejecutar("buscar encuentra por titulo y autor sin distinguir mayusculas",
                () -> probarBuscar(reportes));
        ejecutar("masLargo devuelve el material con mas paginas",
                () -> probarMasLargo(reportes));
        ejecutar("totalPaginas suma todas las paginas",
                () -> probarTotalPaginas(reportes));
        ejecutar("topUsuarios cuenta y desempata por usuario",
                () -> probarTopUsuarios(reportes));
        ejecutar("exportarReporte devuelve una linea por material",
                () -> probarExportar(reportes));
        ejecutar("casos vacios devuelven Optional.empty() y listas vacias",
                Pruebas::probarCasosVacios);

        System.out.printf("%nPruebas ejecutadas: %d | Correctas: %d | Fallidas: %d%n",
                ejecutadas, ejecutadas - fallidas, fallidas);
        if (fallidas > 0) {
            System.exit(1);
        }
    }

    private static void ejecutar(String nombre, Runnable prueba) {
        ejecutadas++;
        try {
            prueba.run();
            System.out.printf("OK    %s%n", nombre);
        } catch (AssertionError | RuntimeException e) {
            fallidas++;
            System.out.printf("FALLA %s -> %s%n", nombre, e.getMessage());
        }
    }

    private static void probarPorTipoYAño(Reportes reportes) {
        List<Material> libros = reportes.porTipoYAño("Libro", 1960, 1989);
        verificar(libros.size() == 7,
                "Se esperaban 7 libros entre 1960 y 1989, se obtuvieron " + libros.size());
        List<String> titulos = libros.stream().map(Material::getTitulo).toList();
        List<String> esperados = List.of(
                "Cien años de soledad",
                "Crónica de una muerte anunciada",
                "El amor en los tiempos del cólera",
                "Eva Luna",
                "La casa de los espíritus",
                "Pedagogía del oprimido",
                "Rayuela");
        verificar(titulos.equals(esperados),
                "Titulos u orden incorrectos. Se obtuvo: " + titulos);

        List<Material> alias = reportes.porTipoYAnio("Libro", 1960, 1989);
        verificar(alias.equals(libros),
                "El alias porTipoYAnio debe devolver el mismo resultado que porTipoYAño");

        List<Material> revistas = reportes.porTipoYAño("revista", 2020, 2024);
        verificar(revistas.size() == 5,
                "Se esperaban 5 revistas entre 2020 y 2024, se obtuvieron " + revistas.size());
    }

    private static void probarTopAutores(Reportes reportes) {
        List<AutorConteo> top = reportes.topAutores(3);
        verificar(top.size() == 3, "Se esperaban 3 autores, se obtuvieron " + top.size());
        verificar(top.get(0).equals(new AutorConteo("Gabriel García Márquez", 3)),
                "Primer autor incorrecto: " + top.get(0));
        verificar(top.get(1).equals(new AutorConteo("Isabel Allende", 2)),
                "Segundo autor incorrecto: " + top.get(1));
        verificar(top.get(2).equals(new AutorConteo("Jorge Luis Borges", 2)),
                "Tercer autor incorrecto: " + top.get(2));
    }

    private static void probarPromedioPorDecada(Reportes reportes) {
        Map<Integer, Double> promedios = reportes.promedioPaginasPorDecada();
        verificar(promedios.size() == 5,
                "Se esperaban 5 decadas, se obtuvieron " + promedios.size());
        verificar(cerca(promedios.get(1940), 160.0), "1940 incorrecto: " + promedios.get(1940));
        verificar(cerca(promedios.get(1950), 320.0), "1950 incorrecto: " + promedios.get(1950));
        verificar(cerca(promedios.get(1960), 437.0), "1960 incorrecto: " + promedios.get(1960));
        verificar(cerca(promedios.get(1980), 320.25), "1980 incorrecto: " + promedios.get(1980));
        verificar(cerca(promedios.get(2020), 92.0), "2020 incorrecto: " + promedios.get(2020));
        verificar(promedios.keySet().stream().toList().equals(List.of(1940, 1950, 1960, 1980, 2020)),
                "Las claves no estan ordenadas: " + promedios.keySet());
    }

    private static void probarResumenDisponibilidad(Reportes reportes) {
        ResumenDisponibilidad resumen = reportes.resumenDisponibilidad();
        verificar(resumen.disponibles() == 7,
                "Se esperaban 7 disponibles, se obtuvieron " + resumen.disponibles());
        verificar(resumen.prestados() == 3,
                "Se esperaban 3 prestados, se obtuvieron " + resumen.prestados());
        verificar(resumen.noPrestables() == 5,
                "Se esperaban 5 no prestables, se obtuvieron " + resumen.noPrestables());
        verificar(cerca(resumen.porcentajePrestados(), 30.0),
                "Se esperaba 30.0%, se obtuvo " + resumen.porcentajePrestados());
    }

    private static void probarBuscar(Reportes reportes) {
        List<Material> garcia = reportes.buscar("garcía");
        verificar(garcia.size() == 3,
                "Se esperaban 3 coincidencias para 'garcía', se obtuvieron " + garcia.size());
        List<String> titulos = garcia.stream().map(Material::getTitulo).toList();
        verificar(titulos.equals(List.of(
                "Cien años de soledad",
                "Crónica de una muerte anunciada",
                "El amor en los tiempos del cólera")),
                "Titulos u orden incorrectos: " + titulos);

        List<Material> borges = reportes.buscar("borges");
        verificar(borges.size() == 2,
                "Se esperaban 2 coincidencias para 'borges', se obtuvieron " + borges.size());

        List<Material> sinTilde = reportes.buscar("garcia");
        verificar(sinTilde.size() == 3,
                "Se esperaban 3 coincidencias para 'garcia' (sin tilde), se obtuvieron " + sinTilde.size());

        List<Material> mayusculas = reportes.buscar("GARCÍA");
        verificar(mayusculas.size() == 3,
                "Se esperaban 3 coincidencias para 'GARCÍA', se obtuvieron " + mayusculas.size());
    }

    private static void probarMasLargo(Reportes reportes) {
        Optional<Material> masLargo = reportes.masLargo();
        verificar(masLargo.isPresent(), "masLargo no deberia estar vacio con el dataset");
        verificar(masLargo.get().getTitulo().equals("Rayuela"),
                "Se esperaba Rayuela, se obtuvo " + masLargo.get().getTitulo());
        verificar(masLargo.get().getPaginas() == 600,
                "Se esperaban 600 paginas, se obtuvieron " + masLargo.get().getPaginas());
    }

    private static void probarTotalPaginas(Reportes reportes) {
        verificar(reportes.totalPaginas() == 3692,
                "Se esperaban 3692 paginas, se obtuvieron " + reportes.totalPaginas());
    }

    private static void probarTopUsuarios(Reportes reportes) {
        List<UsuarioConteo> top = reportes.topUsuarios(2);
        verificar(top.size() == 2, "Se esperaban 2 usuarios, se obtuvieron " + top.size());
        verificar(top.get(0).equals(new UsuarioConteo("Luis", 3)),
                "Primer usuario incorrecto: " + top.get(0));
        verificar(top.get(1).equals(new UsuarioConteo("Marta", 3)),
                "Segundo usuario incorrecto: " + top.get(1));
    }

    private static void probarExportar(Reportes reportes) {
        String exportado = reportes.exportarReporte();
        verificar(exportado.lines().count() == 15,
                "Se esperaban 15 lineas, se obtuvieron " + exportado.lines().count());
        verificar(exportado.contains("LIB-001") && exportado.contains("REV-005"),
                "El catalogo exportado no contiene los codigos esperados");
    }

    private static void probarCasosVacios() {
        Reportes vacio = new Reportes(List.of(), List.of());
        verificar(vacio.masLargo().isEmpty(), "masLargo debe devolver Optional.empty() sin materiales");
        verificar(vacio.buscar("cualquiera").isEmpty(), "buscar debe devolver una lista vacia sin coincidencias");
        verificar(vacio.porTipoYAño("Libro", 1900, 2100).isEmpty(),
                "porTipoYAño debe devolver una lista vacia sin materiales");
        verificar(vacio.totalPaginas() == 0, "totalPaginas debe ser 0 sin materiales");
    }

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    private static boolean cerca(double valor, double esperado) {
        return Math.abs(valor - esperado) < 0.0001;
    }
}
