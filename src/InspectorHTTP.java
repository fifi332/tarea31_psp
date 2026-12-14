import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Scanner;

public class InspectorHTTP {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Introduce una URL (ej. https://www.google.es): ");
        String urlTexto = sc.nextLine();

        try {
            //Asi se crea el clinte con tiempo limite(es el navegador)
            HttpClient cliente = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(4)).build();

            //Construir la peticion con tiempo limite de respuesta
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create(urlTexto))
                    .timeout(Duration.ofSeconds(4))
                    .GET().build();

            //Enviar la peticion y guardar la respuesta
            HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());

            int codigo = respuesta.statusCode();
            String cuerpo = respuesta.body();

            //Significados de los codigos de estado
            String significado = "Otro codigo";
            if (codigo >= 200 && codigo < 300){
                significado = "Exito";
            } else if (codigo >= 300 && codigo < 400){
                significado = "Redireccion";
            } else if (codigo >= 400 && codigo < 500) {
                significado = "Error del cliente";
            } else if (codigo >= 500 && codigo < 600) {
                significado = "Error del servidor";
            }

            //Muestra los resultados por consola
            System.out.println("Codigo de estado: " + codigo);
            System.out.printf("Significado: " + significado);
            System.out.println("\nNumero de caracteres: " + cuerpo.length());

            //Si es 200, guarda el HTML en pagina.html
            if (codigo == 200){
                Files.writeString(Path.of("pagina.html"),cuerpo);
                System.out.println("HTML guardado en pagina.html");
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Error: La URL está mal escrita");
        } catch (HttpTimeoutException e) {
            System.out.println("Error: Se ha agotado el tiempo límite de 4 segundos.");
        } catch (IOException e) {
            System.out.println("Error: No hay conexión o no se pudo contactar con el servidor.");
        } catch (InterruptedException e) {
            System.out.println("Error: La petición fue interrumpida.");
        }
    }
}