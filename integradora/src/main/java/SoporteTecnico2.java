import java.util.Scanner;


// Sistema de Soporte Técnico Básico.
// Permite configurar el registro de técnicos, levantamiento, asignación,
// seguimiento y cierre de tickets con arreglos para almacenar en el sistema.

// Equipo: "LD".
// Versión: 2.0.


public class SoporteTecnico2 {


    // Scanner global para usarlo en todos los metodos.

    static Scanner entrada = new Scanner(System.in);

    // Limites y tarifa por hora

    static int MAX_TECNICOS = 20;
    static int MAX_TICKETS = 50;
    static double TARIFA = 250.0;

    // Arreglos para guardar a los tecnicos.

    static String[] nombresTec = new String[MAX_TECNICOS];
    static String[] especialidadTec = new String[MAX_TECNICOS];
    static int[] ticketsActivosTec = new int[MAX_TECNICOS];
    static int contTecnicos = 0;

    // Arreglos para guardar los tickets.

    static String[] folios = new String[MAX_TICKETS];
    static String[] solicitantes = new String[MAX_TICKETS];
    static String[] departamentos = new String[MAX_TICKETS];
    static String[] tiposProblema = new String[MAX_TICKETS];
    static String[] descripciones = new String[MAX_TICKETS];
    static String[] prioridades = new String[MAX_TICKETS];
    static String[] estados = new String[MAX_TICKETS];
    static String[] tecAsignado = new String[MAX_TICKETS];
    static String[] comentarios = new String[MAX_TICKETS];
    static double[] horas = new double[MAX_TICKETS];
    static double[] pagos = new double[MAX_TICKETS];
    static int contTickets = 0;

    public static void main(String[] args) {

        // Primero validamos el inicio de sesión.

        if (!login()) {
            System.out.println("Superaste los 3 intentos. Cerrando programa...");
            return;
        }

        // Menu de opciones.

        int op = 0;
        do {
            mostrarMenu();
            System.out.print("Elige una opcion: ");
            op = entrada.nextInt();

            // Limpiar la entrada de texto.

            entrada.nextLine();

            switch (op) {
                case 1:
                    registrarTecnico();
                    break;
                case 2:
                    verTecnicos();
                    break;
                case 3:
                    levantarTicket();
                    break;
                case 4:
                    verReportes();
                    break;
                case 5:
                    darSeguimiento();
                    break;
                case 6:
                    cambiarPrioridad();
                    break;
                case 7:
                    cerrarReporte();
                    break;
                case 8:
                    System.out.print("Seguro que quieres salir? (1. Si / 2. No): ");
                    int resp = entrada.nextInt();
                    entrada.nextLine();
                    if (resp != 1) {
                        op = 0; // Para que no se salga del ciclo.
                    }
                    break;
                default:
                    System.out.println("Opcion invalida, intenta de nuevo.");
            }
        } while (op != 8);

        mostrarEstadisticas();
    }

    // Metodo para validar usuario y contraseña.

    public static boolean login() {
        String userAdmin = "admin";
        String passAdmin = "1234";
        int intentos = 0;

        // Recibe como valor el usuario y contraseña como cadena.

        System.out.println("=== INICIO DE SESION ===");
        while (intentos < 3) {
            System.out.print("Usuario: ");
            String user = entrada.nextLine();
            System.out.print("Contrasena: ");
            String pass = entrada.nextLine();

            // Compara el usuario y la contraseña.
            // Si es True devuelve como valor verdadero.
            // En caso de ser False niega la entrada y el contador suma 1 a los intentos.

            if (user.equals(userAdmin) && pass.equals(passAdmin)) {
                System.out.println("Bienvenido!");
                return true;
            } else {
                intentos++;
                System.out.println("Incorrecto. Te quedan " + (3 - intentos) + " intentos.");
            }
        }
        return false;
    }

    public static void mostrarMenu() {
        System.out.println("\n=== MENU SOPORTE TECNICO ===");
        System.out.println("1. Registrar tecnico");
        System.out.println("2. Ver tecnicos");
        System.out.println("3. Levantar ticket");
        System.out.println("4. Ver reportes");
        System.out.println("5. Dar seguimiento");
        System.out.println("6. Cambiar prioridad");
        System.out.println("7. Cerrar reporte");
        System.out.println("8. Salir");
    }

    public static void registrarTecnico() {
        if (contTecnicos >= MAX_TECNICOS) {
            System.out.println("Ya no hay espacio para mas tecnicos.");
            return;
        }

        String nombre = leerTexto("Nombre del tecnico: ");

        // Revisar que no este repetido

        for (int i = 0; i < contTecnicos; i++) {
            if (nombresTec[i].equalsIgnoreCase(nombre)) {
                System.out.println("Ese tecnico ya esta registrado.");
                return;
            }
        }

        String esp = pedirArea("Especialidad (1. Redes / 2. Software / 3. Hardware): ");

        nombresTec[contTecnicos] = nombre;
        especialidadTec[contTecnicos] = esp;
        ticketsActivosTec[contTecnicos] = 0;
        contTecnicos++;

        System.out.println("Tecnico guardado!");
    }

    public static void verTecnicos() {
        System.out.println("\n--- TECNICOS REGISTRADOS ---");
        if (contTecnicos == 0) {
            System.out.println("No hay tecnicos todavia.");
            return;
        }

        for (int i = 0; i < contTecnicos; i++) {
            System.out.println((i + 1) + ". " + nombresTec[i] + " | Area: " + especialidadTec[i] + " | Tickets activos: " + ticketsActivosTec[i]);
        }
    }

    public static void levantarTicket() {
        if (contTecnicos == 0) {
            System.out.println("Primero tienes que registrar al menos un tecnico.");
            return;
        }
        if (contTickets >= MAX_TICKETS) {
            System.out.println("Ya se llego al limite de tickets.");
            return;
        }

        String solicitante = leerTexto("Nombre del solicitante: ");
        String depto = pedirArea("Departamento (1. Redes / 2. Software / 3. Hardware): ");
        String tipo = leerTexto("Tipo de problema: ");
        String desc = leerTexto("Descripcion: ");
        String prio = pedirPrioridad("Prioridad (1. Alta / 2. Media / 3. Baja): ");

        int posTec = buscarMejorTecnico(depto);
        String folio = crearFolio();

        folios[contTickets] = folio;
        solicitantes[contTickets] = solicitante;
        departamentos[contTickets] = depto;
        tiposProblema[contTickets] = tipo;
        descripciones[contTickets] = desc;
        prioridades[contTickets] = prio;
        estados[contTickets] = "Abierto";
        tecAsignado[contTickets] = nombresTec[posTec];
        comentarios[contTickets] = "";
        horas[contTickets] = 0;
        pagos[contTickets] = 0;

        ticketsActivosTec[posTec]++;
        contTickets++;

        System.out.println("\n--- TICKET GENERADO ---");
        System.out.println("Folio: " + folio);
        System.out.println("Tecnico asignado: " + nombresTec[posTec] + " (" + especialidadTec[posTec] + ")");
        System.out.println("Estado: Abierto");
    }

    // Busca al tecnico de esa area con menos tickets, o al mas desocupado en general.

    public static int buscarMejorTecnico(String depto) {
        int posEspecialista = -1;
        int posGeneral = 0;

        for (int i = 0; i < contTecnicos; i++) {
            if (ticketsActivosTec[i] < ticketsActivosTec[posGeneral]) {
                posGeneral = i;
            }
            if (especialidadTec[i].equalsIgnoreCase(depto)) {
                if (posEspecialista == -1 || ticketsActivosTec[i] < ticketsActivosTec[posEspecialista]) {
                    posEspecialista = i;
                }
            }
        }

        if (posEspecialista != -1) {
            return posEspecialista;
        } else {
            return posGeneral;
        }
    }

    // Genera el codigo de 10 letras y numeros usando Math.random()

    public static String crearFolio() {
        String letras = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        String folio = "";
        boolean existe = false;

        do {
            folio = "";
            for (int i = 0; i < 10; i++) {
                int posRandom = (int) (Math.random() * letras.length());
                folio = folio + letras.charAt(posRandom);
            }

            existe = false;
            for (int i = 0; i < contTickets; i++) {
                if (folios[i].equals(folio)) {
                    existe = true;
                    break;
                }
            }
        } while (existe);

        return folio;
    }

    public static void verReportes() {
        if (contTickets == 0) {
            System.out.println("No hay tickets registrados.");
            return;
        }

        System.out.println("1. Todos | 2. Abiertos | 3. En proceso | 4. Cerrados");
        int filtro = leerOpcion("Elige filtro: ", 1, 4);

        String buscarEstado = "TODOS";
        if (filtro == 2) buscarEstado = "Abierto";
        if (filtro == 3) buscarEstado = "En proceso";
        if (filtro == 4) buscarEstado = "Cerrado";

        System.out.println("\n--- REPORTES ---");
        int encontrados = 0;

        for (int i = 0; i < contTickets; i++) {
            if (buscarEstado.equals("TODOS") || estados[i].equals(buscarEstado)) {
                encontrados++;
                System.out.println("Folio: " + folios[i] + " | Estado: " + estados[i] + " | Prioridad: " + prioridades[i]);
                System.out.println("Depto: " + departamentos[i] + " | Solicitante: " + solicitantes[i] + " | Tecnico: " + tecAsignado[i]);
                System.out.println("Problema: " + tiposProblema[i] + " - " + descripciones[i]);
                if (!comentarios[i].equals("")) {
                    System.out.println("Seguimiento: " + comentarios[i]);
                }
                System.out.println("-----------------------------------------");
            }
        }

        if (encontrados == 0) {
            System.out.println("No se encontraron tickets con ese estado.");
        }
    }

    public static int buscarPorFolio() {
        if (contTickets == 0) {
            System.out.println("No hay tickets.");
            return -1;
        }
        String f = leerTexto("Ingresa el folio del ticket: ");
        for (int i = 0; i < contTickets; i++) {
            if (folios[i].equalsIgnoreCase(f)) {
                return i;
            }
        }
        System.out.println("No se encontro ese folio.");
        return -1;
    }
    public static void darSeguimiento() {
        int pos = buscarPorFolio();
        if (pos == -1) return;
        if (estados[pos].equals("Cerrado")) {
            System.out.println("No puedes comentar un ticket cerrado.");
            return;
        }
        String nota = leerTexto("Escribe el comentario: ");
        if (comentarios[pos].equals("")) {
            comentarios[pos] = "[" + nota + "]";
        } else {
            comentarios[pos] = comentarios[pos] + " [" + nota + "]";
        }
        if (estados[pos].equals("Abierto")) {
            estados[pos] = "En proceso";
        }
        System.out.println("Comentario agregado. Nuevo estado: " + estados[pos]);
    }
    public static void cambiarPrioridad() {
        int pos = buscarPorFolio();
        if (pos == -1) return;
        if (estados[pos].equals("Cerrado")) {
            System.out.println("El ticket ya esta cerrado, no se puede cambiar.");
            return;
        }
        System.out.println("Prioridad actual: " + prioridades[pos]);
        prioridades[pos] = pedirPrioridad("Nueva prioridad (1. Alta / 2. Media / 3. Baja): ");
        System.out.println("Prioridad cambiada a " + prioridades[pos]);
    }
    public static void cerrarReporte() {
        int pos = buscarPorFolio();
        if (pos == -1) return;
        if (estados[pos].equals("Cerrado")) {
            System.out.println("Ese ticket ya esta cerrado.");
            return;
        }
        double hrs = 0;
        do {
            System.out.print("Horas trabajadas por el tecnico: ");
            hrs = entrada.nextDouble();
            entrada.nextLine();
            if (hrs <= 0) {
                System.out.println("Las horas deben ser mayor a 0.");
            }
        } while (hrs <= 0);
        double totalPagar = hrs * TARIFA;
        horas[pos] = hrs;
        pagos[pos] = totalPagar;
        estados[pos] = "Cerrado";

        // Restarle el ticket activo al tecnico

        for (int i = 0; i < contTecnicos; i++) {
            if (nombresTec[i].equals(tecAsignado[pos])) {
                ticketsActivosTec[i]--;
                break;
            }
        }
        System.out.println("\n=== TICKET CERRADO ===");
        System.out.println("Folio: " + folios[pos]);
        System.out.println("Tecnico: " + tecAsignado[pos]);
        System.out.println("Horas: " + hrs);
        System.out.println("Total a pagar ($250/hr): $" + totalPagar);
    }
    public static void mostrarEstadisticas() {
        int abiertos = 0;
        int proceso = 0;
        int cerrados = 0;
        double dinero = 0;
        for (int i = 0; i < contTickets; i++) {
            if (estados[i].equals("Abierto")) {
                abiertos++;
            } else if (estados[i].equals("En proceso")) {
                proceso++;
            } else if (estados[i].equals("Cerrado")) {
                cerrados++;
                dinero = dinero + pagos[i];
            }
        }
        System.out.println("\n=== RESUMEN DEL SISTEMA ===");
        System.out.println("Tecnicos registrados: " + contTecnicos);
        System.out.println("Total de tickets: " + contTickets);
        System.out.println("Abiertos: " + abiertos);
        System.out.println("En proceso: " + proceso);
        System.out.println("Cerrados: " + cerrados);
        System.out.println("Total pagado: $" + dinero);
        System.out.println("Fin del programa.");
    }
    // Metodos para no repetir tanto codigo al pedir datos

    public static String pedirArea(String msg) {
        int op = leerOpcion(msg, 1, 3);
        if (op == 1) return "Redes";
        if (op == 2) return "Software";
        return "Hardware";
    }
    public static String pedirPrioridad(String msg) {
        int op = leerOpcion(msg, 1, 3);
        if (op == 1) return "Alta";
        if (op == 2) return "Media";
        return "Baja";
    }
    public static String leerTexto(String msg) {
        String txt = "";
        while (txt.equals("")) {
            System.out.print(msg);
            txt = entrada.nextLine().trim();
            if (txt.equals("")) {
                System.out.println("No puedes dejar este campo vacio.");
            }
        }
        return txt;
    }
    public static int leerOpcion(String msg, int min, int max) {
        int num = 0;
        do {
            System.out.print(msg);
            num = entrada.nextInt();
            entrada.nextLine();
            if (num < min || num > max) {
                System.out.println("Elige un numero entre " + min + " y " + max);
            }
        } while (num < min || num > max);
        return num;
    }
}