package hjlxa4.domparse.hu;

import java.io.IOException;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;

/** Beolvassa, konzolra írja és fájlba menti a teljes XML-dokumentumot. */
public final class HJLXA4DomRead {
    private static final String DEFAULT_XML = "HJLXA4_XML.xml";

    private HJLXA4DomRead() {
    }

    /** Beolvassa a megadott vagy alapértelmezett XML-t, majd kiírja és elmenti. */
    public static void main(String[] args) throws Exception {
        Path input = resolveInputPath(args);
        Document document = loadDocument(input);
        Path output = args.length > 1
                ? Paths.get(args[1]).toAbsolutePath()
                : input.getParent().resolve("HJLXA4_XML_read.xml");

        System.out.println("A teljes XML-dokumentum:");
        System.out.println(toXmlString(document));
        writeDocument(document, output);
        System.out.println("A beolvasott dokumentum mentve: " + output);
    }

    /**
     * Meghatározza a bemeneti XML útvonalát.
     *
     * @param args a parancssori argumentumok; az első a fájl útvonala lehet
     * @return a megtalált XML-fájl abszolút útvonala
     * @throws IOException ha a megadott vagy az alapértelmezett fájl nem található
     */
    static Path resolveInputPath(String[] args) throws IOException {
        if (args.length > 0) {
            Path requested = Paths.get(args[0]).toAbsolutePath();
            if (Files.isRegularFile(requested)) {
                return requested;
            }
            throw new IOException("Az XML-fájl nem található: " + requested);
        }

        Path currentDirectoryFile = Paths.get(DEFAULT_XML).toAbsolutePath();
        if (Files.isRegularFile(currentDirectoryFile)) {
            return currentDirectoryFile;
        }

        Path parentDirectoryFile = Paths.get("..", DEFAULT_XML).toAbsolutePath().normalize();
        if (Files.isRegularFile(parentDirectoryFile)) {
            return parentDirectoryFile;
        }

        throw new IOException("Nem található a(z) " + DEFAULT_XML
                + ". Add meg az XML-fájl elérési útját argumentumként.");
    }

    /**
     * DOM-dokumentummá alakítja az XML-fájlt, külső erőforrások betöltése nélkül.
     *
     * @param input a beolvasandó XML-fájl útvonala
     * @return a feldolgozott XML DOM-reprezentációja
     * @throws Exception ha a fájl nem olvasható vagy hibás XML-t tartalmaz
     */
    static Document loadDocument(Path input) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        factory.setExpandEntityReferences(false);
        return factory.newDocumentBuilder().parse(input.toFile());
    }

    /**
     * Formázott XML-szöveggé alakítja a DOM-dokumentumot.
     *
     * @param document a kiírandó DOM-dokumentum
     * @return a dokumentum XML-szöveges alakja
     * @throws Exception ha az átalakítás nem sikerül
     */
    static String toXmlString(Document document) throws Exception {
        Transformer transformer = createTransformer();
        StringWriter writer = new StringWriter();
        transformer.transform(new DOMSource(document), new StreamResult(writer));
        return writer.toString();
    }

    /**
     * UTF-8 kódolással fájlba írja a DOM-dokumentumot.
     *
     * @param document a mentendő DOM-dokumentum
     * @param output a kimeneti fájl útvonala
     * @throws Exception ha a fájl létrehozása vagy a kiírás nem sikerül
     */
    static void writeDocument(Document document, Path output) throws Exception {
        Transformer transformer = createTransformer();
        try (java.io.OutputStream stream = Files.newOutputStream(output)) {
            transformer.transform(new DOMSource(document), new StreamResult(stream));
        }
    }

    /** Létrehoz egy biztonságos, UTF-8 kódolású és behúzással formázó transzformert. */
    private static Transformer createTransformer() throws Exception {
        TransformerFactory factory = TransformerFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");
        Transformer transformer = factory.newTransformer();
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
        return transformer;
    }
}
