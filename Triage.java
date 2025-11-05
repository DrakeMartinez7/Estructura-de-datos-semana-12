package org.example; //lo pongo por seguridad no se si tengo este paquete ;)

import java.time.LocalDateTime;
import java.util.*;


public class Triage {

    private static class Paciente {
        String nombre;
        int prioridad;
        LocalDateTime registradoEn;
        int ordenLlegada;

        Paciente(String nombre, int prioridad, int ordenLlegada) {
            this.nombre = nombre;
            this.prioridad = prioridad;
            this.registradoEn = LocalDateTime.now();
            this.ordenLlegada = ordenLlegada;
        }

        @Override
        public String toString() {
            String color = switch (prioridad) {
                case 1 -> "Rojo";
                case 2 -> "Amarillo";
                case 3 -> "Verde";
                default -> "Desconocido";
            };
            return nombre + " (" + color + ", llegada #" + ordenLlegada + ")";
        }
    }

    private static class ComparadorTriage implements Comparator<Paciente> {
        @Override
        public int compare(Paciente p1, Paciente p2) {
            if (p1.prioridad != p2.prioridad)
                return Integer.compare(p1.prioridad, p2.prioridad);
            return Integer.compare(p1.ordenLlegada, p2.ordenLlegada);
        }
    }

    private final PriorityQueue<Paciente> colaEspera = new PriorityQueue<>(new ComparadorTriage());
    private final List<Paciente> atendidos = new ArrayList<>();
    private final Deque<Paciente> historial = new ArrayDeque<>();
    private int contadorLlegadas = 0;

    public void registrar(String nombre, int prioridad) {
        if (prioridad < 1 || prioridad > 3) {
            throw new IllegalArgumentException("La prioridad debe ser 1, 2 o 3.");
        }
        Paciente p = new Paciente(nombre, prioridad, contadorLlegadas++);
        colaEspera.add(p);
        System.out.println("Registrado: " + p);
    }

    public Paciente verSiguiente() {
        return colaEspera.peek();
    }

    public Paciente atender() {
        Paciente p = colaEspera.poll();
        if (p != null) {
            atendidos.add(p);
            historial.push(p);
            System.out.println("Atendiendo: " + p);
        } else {
            System.out.println("No hay pacientes en espera.");
        }
        return p;
    }

    public Paciente deshacer() {
        if (historial.isEmpty()) {
            System.out.println("No hay atención para deshacer.");
            return null;
        }
        Paciente ultimo = historial.pop();
        atendidos.remove(ultimo);
        colaEspera.add(ultimo);
        System.out.println("Deshecha última atención. Reinserta: " + ultimo);
        return ultimo;
    }

    public Map<String, Long> contadores() {
        long rojo = colaEspera.stream().filter(p -> p.prioridad == 1).count();
        long amarillo = colaEspera.stream().filter(p -> p.prioridad == 2).count();
        long verde = colaEspera.stream().filter(p -> p.prioridad == 3).count();
        Map<String, Long> map = new LinkedHashMap<>();
        map.put("Rojo", rojo);
        map.put("Amarillo", amarillo);
        map.put("Verde", verde);
        return map;
    }

    public void reporte() {
        System.out.println("====== REPORTE ======");
        System.out.println("En espera:");
        colaEspera.stream()
                .sorted(new ComparadorTriage())
                .forEach(System.out::println);

        System.out.println("\nAtendidos:");
        atendidos.forEach(System.out::println);
        System.out.println("=====================");
    }

    // 🔹 método principal
    public static void main(String[] args) {
        Triage triage = new Triage();

        triage.registrar("Ana", 2);
        triage.registrar("Carlos", 1);
        triage.registrar("Beatriz", 3);
        triage.registrar("Luis", 1);

        System.out.println("\nSiguiente paciente: " + triage.verSiguiente());

        triage.atender();
        triage.atender();

        System.out.println("\nContadores: " + triage.contadores());

        triage.reporte();

        triage.deshacer();

        triage.reporte();
    }
}
