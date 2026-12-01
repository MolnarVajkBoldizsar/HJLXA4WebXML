package hjlxa4.domparse.hu;

import java.nio.file.Path;
import java.nio.file.Paths;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/** Négy valós F1-adatot fűz hozzá az XML-hez, majd konzolra írja és menti az eredményt. */
public final class HJLXA4DomModify {
    private HJLXA4DomModify() {
    }

    /** Beolvassa az XML-t, elvégzi a példamódosításokat, majd kiírja és elmenti. */
    public static void main(String[] args) throws Exception {
        Path input = HJLXA4DomRead.resolveInputPath(args);
        Path output = args.length > 1
                ? Paths.get(args[1]).toAbsolutePath()
                : input.getParent().resolve("HJLXA4_XML_modified.xml");
        Document document = HJLXA4DomRead.loadDocument(input);

        addParticipation(document, "reszvetel5", "futam1", "leclerc", "4", "12",
                "Charles Leclerc 4. helyezése a 2024-es Magyar Nagydíjon");
        addParticipation(document, "reszvetel6", "futam2", "norris", "3", "15",
                "Lando Norris 3. helyezése a 2024-es Olasz Nagydíjon");
        addSponsor(document, "mclaren", "Dell Technologies");
        addSponsor(document, "ferrari", "Banco Santander");

        System.out.println("Négy módosítás elkészült. A módosított XML:");
        System.out.println(HJLXA4DomRead.toXmlString(document));
        HJLXA4DomRead.writeDocument(document, output);
        System.out.println("A módosított dokumentum mentve: " + output);
    }

    /** Új futameredményt ad a részvételekhez, az adatot leíró XML-megjegyzéssel együtt. */
    private static void addParticipation(
            Document document,
            String id,
            String raceId,
            String driverId,
            String position,
            String points,
            String comment) {
        Element participations = (Element) document.getElementsByTagName("Resztvetelek").item(0);
        participations.appendChild(document.createComment(" " + comment + " "));

        Element participation = document.createElement("ResztVetel");
        participation.setAttribute("id", id);
        participation.setAttribute("FutamRef", raceId);
        participation.setAttribute("PilotaRef", driverId);
        appendTextElement(document, participation, "Pozicio", position);
        appendTextElement(document, participation, "Pontszam", points);
        participations.appendChild(participation);
    }

    /** Új szponzort fűz a megadott azonosítójú csapathoz. */
    private static void addSponsor(Document document, String teamId, String sponsorName) {
        Element team = findTeam(document, teamId);
        team.appendChild(document.createComment(" " + sponsorName + " - szponzor "));
        appendTextElement(document, team, "Szponzor", sponsorName);
    }

    /** Megkeresi a csapatot a CSID attribútuma alapján. */
    private static Element findTeam(Document document, String teamId) {
        org.w3c.dom.NodeList teams = document.getElementsByTagName("Csapat");
        for (int i = 0; i < teams.getLength(); i++) {
            Element team = (Element) teams.item(i);
            if (teamId.equals(team.getAttribute("CSID"))) {
                return team;
            }
        }
        throw new IllegalStateException("Nem található csapat ezzel az azonosítóval: " + teamId);
    }

    /** Szöveges tartalmú elemet hoz létre, és hozzáfűzi a szülőelemhez. */
    private static void appendTextElement(
            Document document, Element parent, String tagName, String value) {
        Element element = document.createElement(tagName);
        element.appendChild(document.createTextNode(value));
        parent.appendChild(element);
    }
}
