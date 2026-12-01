package hjlxa4.domparse.hu;

import java.nio.file.Path;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/** Négy DOM-alapú lekérdezést mutat be XPath használata nélkül. */
public final class HJLXA4DomQuery {
    private HJLXA4DomQuery() {
    }

    /** Beolvassa a dokumentumot, majd sorban végrehajtja a négy lekérdezést. */
    public static void main(String[] args) throws Exception {
        Path input = HJLXA4DomRead.resolveInputPath(args);
        Document document = HJLXA4DomRead.loadDocument(input);

        queryRaceLocations(document);
        queryDriversAndTeams(document);
        queryRaceWinners(document);
        queryTeamSponsors(document);
    }

    /** A futam helyszínére az XML-ben tárolt helyszínazonosító alapján keres rá. */
    private static void queryRaceLocations(Document document) {
        System.out.println("\n1. Futamok és helyszíneik");
        NodeList races = document.getElementsByTagName("Futam");
        for (int i = 0; i < races.getLength(); i++) {
            Element race = (Element) races.item(i);
            Element location = findByAttribute(
                    document, "Helyszin", "HID", race.getAttribute("HelyszinRef"));
            System.out.println(textOf(race, "Datum") + " - "
                    + textOf(location, "Varos") + ", " + textOf(location, "Orszag"));
        }
    }

    private static void queryDriversAndTeams(Document document) {
        System.out.println("\n2. Pilóták és csapataik");
        NodeList drivers = document.getElementsByTagName("Pilota");
        for (int i = 0; i < drivers.getLength(); i++) {
            Element driver = (Element) drivers.item(i);
            Element team = findByAttribute(
                    document, "Csapat", "CSID", driver.getAttribute("CsapatRef"));
            System.out.println(textOf(driver, "Nev") + " - " + textOf(team, "CsapatNev"));
        }
    }

    /** Megkeresi az első helyezetteket, és kiírja a nevüket a futam dátumával. */
    private static void queryRaceWinners(Document document) {
        System.out.println("\n3. Futamgyőztesek");
        NodeList participations = document.getElementsByTagName("ResztVetel");
        for (int i = 0; i < participations.getLength(); i++) {
            Element participation = (Element) participations.item(i);
            if ("1".equals(textOf(participation, "Pozicio"))) {
                Element driver = findByAttribute(
                        document, "Pilota", "PID", participation.getAttribute("PilotaRef"));
                Element race = findByAttribute(
                        document, "Futam", "FID", participation.getAttribute("FutamRef"));
                System.out.println(textOf(race, "Datum") + " - " + textOf(driver, "Nev"));
            }
        }
    }

    private static void queryTeamSponsors(Document document) {
        System.out.println("\n4. Csapatok és szponzoraik");
        NodeList teams = document.getElementsByTagName("Csapat");
        for (int i = 0; i < teams.getLength(); i++) {
            Element team = (Element) teams.item(i);
            System.out.print(textOf(team, "CsapatNev") + ": ");
            NodeList sponsors = team.getElementsByTagName("Szponzor");
            for (int j = 0; j < sponsors.getLength(); j++) {
                if (j > 0) {
                    System.out.print(", ");
                }
                System.out.print(sponsors.item(j).getTextContent().trim());
            }
            System.out.println();
        }
    }

    /** Megkeresi az adott nevű elemet, amelynek attribútuma megegyezik a keresett értékkel. */
    private static Element findByAttribute(
            Document document, String tagName, String attributeName, String value) {
        NodeList elements = document.getElementsByTagName(tagName);
        for (int i = 0; i < elements.getLength(); i++) {
            Element element = (Element) elements.item(i);
            if (value.equals(element.getAttribute(attributeName))) {
                return element;
            }
        }
        throw new IllegalStateException(
                "Nem található " + tagName + " elem, ahol " + attributeName + " = " + value);
    }

    private static String textOf(Element parent, String tagName) {
        NodeList elements = parent.getElementsByTagName(tagName);
        if (elements.getLength() == 0) {
            throw new IllegalStateException(
                    "Hiányzó " + tagName + " elem a(z) " + parent.getTagName() + " elemben.");
        }
        return elements.item(0).getTextContent().trim();
    }
}
