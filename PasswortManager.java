import java.util.ArrayList;
import java.util.Scanner;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PasswortManager {

    // ── Innere Klasse Eintrag ─────────────────────────────────
    static class Eintrag {
        String dienst;      // z.B. "Gmail", "Netflix"
        String benutzername;
        String passwort;
        String datum;       // wann wurde es gespeichert

        public Eintrag(String dienst, String benutzername, String passwort) {
            this.dienst = dienst;
            this.benutzername = benutzername;
            this.passwort = passwort;
            this.datum = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
        }

        public String alsText() {
            return "Dienst: " + dienst +
                   " | Benutzer: " + benutzername +
                   " | Passwort: " + passwort +
                   " | Gespeichert: " + datum;
        }
    }

    // ── Liste aller Einträge ──────────────────────────────────
    static ArrayList<Eintrag> eintraege = new ArrayList<>();

    // ── Zeichensätze für Passwort-Generator ──────────────────
    static String grossbuchstaben = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    static String kleinbuchstaben = "abcdefghijklmnopqrstuvwxyz";
    static String zahlen          = "0123456789";
    static String sonderzeichen   = "!@#$%&*?+-";

    // ── Hauptprogramm ─────────────────────────────────────────
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int auswahl = 0;

        System.out.println("==========================================");
        System.out.println("   PASSWORT-MANAGER");
        System.out.println("==========================================");

        while (auswahl != 6) {
            System.out.println("\nWas möchten Sie tun?");
            System.out.println("1 - Passwort hinzufügen");
            System.out.println("2 - Passwort generieren");
            System.out.println("3 - Alle Einträge anzeigen");
            System.out.println("4 - Eintrag suchen");
            System.out.println("5 - Einträge speichern");
            System.out.println("6 - Beenden");
            System.out.print("Ihre Auswahl: ");

            auswahl = scanner.nextInt();
            scanner.nextLine();

            if (auswahl == 1) {
                eintragHinzufuegen(scanner);
            } else if (auswahl == 2) {
                passwortGenerieren(scanner);
            } else if (auswahl == 3) {
                alleEintraegeAnzeigen();
            } else if (auswahl == 4) {
                eintragSuchen(scanner);
            } else if (auswahl == 5) {
                eintraegeSpeichern();
            } else if (auswahl == 6) {
                System.out.println("\nProgramm beendet. Auf Wiedersehen!");
            } else {
                System.out.println("Ungültige Auswahl. Bitte 1-6 eingeben.");
            }
        }

        scanner.close();
    }

    // ── Methode 1: Eintrag hinzufügen ────────────────────────
    static void eintragHinzufuegen(Scanner scanner) {
        System.out.println("\n── Neuen Eintrag hinzufügen ──");

        System.out.print("Dienst (z.B. Gmail): ");
        String dienst = scanner.nextLine();

        System.out.print("Benutzername / Email: ");
        String benutzername = scanner.nextLine();

        System.out.print("Passwort: ");
        String passwort = scanner.nextLine();

        // Passwortstärke prüfen
        String staerke = staerkePruefen(passwort);
        System.out.println("Passwortstärke: " + staerke);

        // Eintrag erstellen und speichern
        Eintrag neuerEintrag = new Eintrag(dienst, benutzername, passwort);
        eintraege.add(neuerEintrag);

        System.out.println("Eintrag für '" + dienst + "' wurde gespeichert!");
    }

    // ── Methode 2: Passwort generieren ───────────────────────
    static void passwortGenerieren(Scanner scanner) {
        System.out.println("\n── Passwort generieren ──");

        System.out.print("Gewünschte Länge (8-32): ");
        int laenge = scanner.nextInt();
        scanner.nextLine();

        // Länge prüfen
        if (laenge < 8) laenge = 8;
        if (laenge > 32) laenge = 32;

        System.out.print("Großbuchstaben? (ja/nein): ");
        boolean gross = scanner.nextLine().equalsIgnoreCase("ja");

        System.out.print("Zahlen? (ja/nein): ");
        boolean mitZahlen = scanner.nextLine().equalsIgnoreCase("ja");

        System.out.print("Sonderzeichen? (ja/nein): ");
        boolean sonder = scanner.nextLine().equalsIgnoreCase("ja");

        // Zeichenpool zusammenbauen
        String zeichenPool = kleinbuchstaben;
        if (gross)       zeichenPool += grossbuchstaben;
        if (mitZahlen)   zeichenPool += zahlen;
        if (sonder)      zeichenPool += sonderzeichen;

        // Zufälliges Passwort bauen
        String generiert = "";
        for (int i = 0; i < laenge; i++) {
            int zufallsIndex = (int) (Math.random() * zeichenPool.length());
            generiert += zeichenPool.charAt(zufallsIndex);
        }

        System.out.println("\nGeneriertes Passwort: " + generiert);
        System.out.println("Passwortstärke: " + staerkePruefen(generiert));

        // Direkt speichern?
        System.out.print("\nDieses Passwort speichern? (ja/nein): ");
        String speichern = scanner.nextLine();

        if (speichern.equalsIgnoreCase("ja")) {
            System.out.print("Für welchen Dienst? ");
            String dienst = scanner.nextLine();
            System.out.print("Benutzername / Email: ");
            String benutzername = scanner.nextLine();

            eintraege.add(new Eintrag(dienst, benutzername, generiert));
            System.out.println("Gespeichert!");
        }
    }

    // ── Methode 3: Alle Einträge anzeigen ────────────────────
    static void alleEintraegeAnzeigen() {
        System.out.println("\n── Alle Einträge ──");

        if (eintraege.size() == 0) {
            System.out.println("Keine Einträge vorhanden.");
            return;
        }

        for (int i = 0; i < eintraege.size(); i++) {
            System.out.println((i + 1) + ". " + eintraege.get(i).alsText());
        }

        System.out.println("Gesamt: " + eintraege.size() + " Eintrag/Einträge");
    }

    // ── Methode 4: Eintrag suchen ────────────────────────────
    static void eintragSuchen(Scanner scanner) {
        System.out.println("\n── Eintrag suchen ──");
        System.out.print("Dienstname suchen: ");
        String suchbegriff = scanner.nextLine().toLowerCase();

        boolean gefunden = false;

        for (int i = 0; i < eintraege.size(); i++) {
            Eintrag e = eintraege.get(i);
            if (e.dienst.toLowerCase().contains(suchbegriff)) {
                System.out.println("Gefunden: " + e.alsText());
                gefunden = true;
            }
        }

        if (!gefunden) {
            System.out.println("Kein Eintrag gefunden für: " + suchbegriff);
        }
    }

    // ── Methode 5: Einträge speichern ────────────────────────
    static void eintraegeSpeichern() {
        try {
            String dateiname = "passwoerter_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";

            FileWriter writer = new FileWriter(dateiname);
            writer.write("PASSWORT-MANAGER EXPORT\n");
            writer.write("==========================================\n");
            writer.write("Exportiert am: " +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")) + "\n");
            writer.write("==========================================\n");

            for (int i = 0; i < eintraege.size(); i++) {
                writer.write((i + 1) + ". " + eintraege.get(i).alsText() + "\n");
            }

            writer.write("==========================================\n");
            writer.write("Gesamt: " + eintraege.size() + " Einträge\n");
            writer.close();

            System.out.println("Gespeichert in: " + dateiname);

        } catch (IOException e) {
            System.out.println("Fehler beim Speichern.");
        }
    }

    // ── Hilfsmethode: Passwortstärke prüfen ──────────────────
    static String staerkePruefen(String passwort) {
        int punkte = 0;

        // Länge bewerten
        if (passwort.length() >= 8)  punkte++;
        if (passwort.length() >= 12) punkte++;
        if (passwort.length() >= 16) punkte++;

        // Zeichentypen prüfen
        boolean hatGross    = false;
        boolean hatKlein    = false;
        boolean hatZahl     = false;
        boolean hatSonder   = false;

        for (int i = 0; i < passwort.length(); i++) {
            char c = passwort.charAt(i);

            if (c >= 'A' && c <= 'Z') hatGross  = true;
            if (c >= 'a' && c <= 'z') hatKlein  = true;
            if (c >= '0' && c <= '9') hatZahl   = true;
            if ("!@#$%&*?+-".indexOf(c) >= 0)  hatSonder = true;
        }

        if (hatGross)  punkte++;
        if (hatKlein)  punkte++;
        if (hatZahl)   punkte++;
        if (hatSonder) punkte++;

        // Bewertung
        if (punkte <= 2) return "Schwach";
        if (punkte <= 4) return "Mittel";
        if (punkte <= 5) return "Stark";
        return "Sehr stark";
    }
}