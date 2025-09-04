import com.sun.net.httpserver.HttpServer; import com.sun.net.httpserver.HttpHandler; import com.sun.net.httpserver.HttpExchange;
import java.io.IOException; import java.io.OutputStream; import java.net.InetSocketAddress; import java.util.*;
public class BetterNoteServer { private static Map<String, Eleve> eleves = new HashMap<>();
public static void main(String[] args) throws IOException {
    HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

    server.createContext("/", exchange -> {
        String response = "Bienvenue sur BetterNote V2 🚀";
        sendResponse(exchange, response);
    });

    server.createContext("/eleves", exchange -> {
        StringBuilder sb = new StringBuilder("📋 Liste des élèves :\n");
        for (String nom : eleves.keySet()) {
            sb.append(" - ").append(nom).append("\n");
        }
        sendResponse(exchange, sb.length() == 0 ? "Aucun élève enregistré." : sb.toString());
    });

    server.createContext("/bulletin", exchange -> {
        Map<String, String> params = queryParams(exchange.getRequestURI().getQuery());
        String nom = params.get("nom");
        Eleve el = eleves.get(nom);
        if (el == null) {
            sendResponse(exchange, "❌ Élève non trouvé.");
        } else {
            sendResponse(exchange, el.getBulletin());
        }
    });

    server.createContext("/note", exchange -> {
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            exchange.sendResponseHeaders(405, -1); // Method Not Allowed
            return;
        }

        Scanner scanner = new Scanner(exchange.getRequestBody()).useDelimiter("&");
        Map<String, String> params = new HashMap<>();
        while (scanner.hasNext()) {
            String[] pair = scanner.next().split("=");
            if (pair.length == 2) params.put(pair[0], pair[1]);
        }

        String nom = params.get("nom");
        String matiere = params.get("matiere");
        double valeur;
        try {
            valeur = Double.parseDouble(params.get("valeur"));
        } catch (Exception e) {
            sendResponse(exchange, "⚠️ Valeur de note invalide.");
            return;
        }

        Eleve el = eleves.computeIfAbsent(nom, Eleve::new);
        el.ajouterNote(matiere, valeur);
        sendResponse(exchange, "📝 Note ajoutée pour " + nom);
    });

    server.setExecutor(null);
    server.start();
    System.out.println("✅ Serveur lancé sur le port 8080");
}

private static void sendResponse(HttpExchange exchange, String response) throws IOException {
    exchange.sendResponseHeaders(200, response.getBytes().length);
    OutputStream os = exchange.getResponseBody();
    os.write(response.getBytes());
    os.close();
}

private static Map<String, String> queryParams(String query) {
    Map<String, String> map = new HashMap<>();
    if (query == null) return map;
    for (String param : query.split("&")) {
        String[] pair = param.split("=");
        if (pair.length == 2) map.put(pair[0], pair[1]);
    }
    return map;
}

static class Note {
    private String matiere;
    private double valeur;

    public Note(String matiere, double valeur) {
        this.matiere = matiere;
        this.valeur = valeur;
    }

    public String getMatiere() {
        return matiere;
    }

    public double getValeur() {
        return valeur;
    }
}

static class Eleve {
    private String nom;
    private List<Note> notes = new ArrayList<>();

    public Eleve(String nom) {
        this.nom = nom;
    }

    public void ajouterNote(String matiere, double valeur) {
        notes.add(new Note(matiere, valeur));
    }

    public String getBulletin() {
        StringBuilder sb = new StringBuilder("📄 Bulletin de " + nom + ":\n");
        double total = 0;
        for (Note note : notes) {
            sb.append(" - ").append(note.getMatiere())
              .append(": ").append(String.format("%.2f", note.getValeur())).append("\n");
            total += note.getValeur();
        }
        double moyenne = notes.isEmpty() ? 0 : total / notes.size();
        sb.append("🎯 Moyenne générale: ").append(String.format("%.2f", moyenne)).append("\n");
        return sb.toString();
    }
}
}
