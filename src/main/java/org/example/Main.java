package org.example;
import java.io.*;

public class Main {

    public static void main(String[] args) {
        // 1. Definición de rutas de archivos (Clase File)
        File archivoEntrada = new File("envios_entrada.csv");
        File archivoValidos = new File("envios_validos.csv");
        File archivoLog = new File("errores.log");
        File carpetaProcesados = new File("procesados");

        // 2. Comprobación de existencia del archivo inicial (Robustez)
        if (!archivoEntrada.exists()) {
            System.err.println("Archivo no encontrado: " + archivoEntrada.getName());
            return; // Finaliza la ejecución si no hay datos que procesar
        }

        double pesoTotalAcumulado = 0;
        int contadorLineas = 0;

        System.out.println("Iniciando procesamiento por lotes...");

        // 3. Uso de try-with-resources para cierre automático de Streams (Limpieza)
        try (
                BufferedReader lector = new BufferedReader(new FileReader(archivoEntrada));
                PrintWriter escritorValidos = new PrintWriter(new FileWriter(archivoValidos));
                PrintWriter escritorLog = new PrintWriter(new FileWriter(archivoLog, true))
        ) {
            String linea;

            // Lectura secuencial línea a línea (Eficiencia de memoria)
            while ((linea = lector.readLine()) != null) {
                contadorLineas++;

                // Ignorar líneas vacías accidentales
                if (linea.trim().isEmpty()) continue;

                // Separación de campos mediante el delimitador punto y coma
                String[] campos = linea.split(";");

                // VALIDACIÓN A: Integridad de columnas (deben ser 4)
                if (campos.length != 4) {
                    escritorLog.println("Línea " + contadorLineas + ": Estructura inválida -> " + linea);
                    continue;
                }

                // Limpieza de espacios en blanco (trim)
                String id = campos[0].trim();
                String destino = campos[1].trim();
                String pesoTexto = campos[2].trim();
                String estado = campos[3].trim();

                // VALIDACIÓN B: Datos obligatorios (Destino no vacío)
                if (destino.isEmpty()) {
                    escritorLog.println("Línea " + contadorLineas + ": ID " + id + " tiene el destino vacío.");
                    continue;
                }

                // VALIDACIÓN C: Formato numérico del peso (Sensor Failures)
                try {
                    double peso = Double.parseDouble(pesoTexto);

                    // Si el flujo llega aquí, el registro es correcto
                    escritorValidos.println(linea);
                    pesoTotalAcumulado += peso;

                } catch (NumberFormatException e) {
                    // Captura errores tipo "ERROR_PESO", "N/A" o "null"
                    escritorLog.println("Línea " + contadorLineas + ": Error de sensor en peso -> " + pesoTexto);
                }
            }

            // Resumen final por consola
            System.out.printf("Proceso finalizado. Total procesado: %.2f Kg%n", pesoTotalAcumulado);

        } catch (IOException e) {
            System.err.println("Error crítico de E/S: " + e.getMessage());
        }

        // 4. Gestión de archivos finalizados (Mover a /procesados)
        gestionarPostProcesado(archivoEntrada, carpetaProcesados);
    }

    private static void gestionarPostProcesado(File origen, File carpetaDestino) {
        // Crear carpeta si no existe (mkdir)
        if (!carpetaDestino.exists()) {
            if (carpetaDestino.mkdir()) {
                System.out.println("Carpeta /procesados creada.");
            }
        }

        // Mover el archivo original
        File destinoFinal = new File(carpetaDestino, origen.getName());
        if (origen.renameTo(destinoFinal)) {
            System.out.println("Archivo original movido a: " + carpetaDestino.getName());
        } else {
            System.err.println("No se pudo mover el archivo. Verifique permisos.");
        }
    }
}
