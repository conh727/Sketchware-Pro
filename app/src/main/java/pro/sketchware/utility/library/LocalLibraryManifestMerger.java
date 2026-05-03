package pro.sketchware.utility.library;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import mod.jbk.util.LogUtil;

public final class LocalLibraryManifestMerger {
    private static final String TAG = "LocalLibraryManifestMerger";
    private static final String ANDROID_NS = "http://schemas.android.com/apk/res/android";
    private static final String ACCESS_EXTERNAL_DTD = "http://javax.xml.XMLConstants/property/accessExternalDTD";
    private static final String ACCESS_EXTERNAL_SCHEMA = "http://javax.xml.XMLConstants/property/accessExternalSchema";
    private static final String ACCESS_EXTERNAL_STYLESHEET = "http://javax.xml.XMLConstants/property/accessExternalStylesheet";

    private LocalLibraryManifestMerger() {
    }

    public static void mergeSafeEntries(File projectManifest, List<HashMap<String, Object>> localLibraries) {
        if (!projectManifest.isFile() || localLibraries.isEmpty()) {
            return;
        }

        try {
            Document projectDocument = parse(projectManifest);
            boolean changed = false;

            for (HashMap<String, Object> localLibrary : localLibraries) {
                Object manifestPath = localLibrary.get("manifestPath");
                if (!(manifestPath instanceof String)) {
                    continue;
                }

                File libraryManifest = new File((String) manifestPath);
                if (!libraryManifest.isFile()) {
                    continue;
                }

                Document libraryDocument = parse(libraryManifest);
                changed |= mergeTopLevelEntries(projectDocument, libraryDocument);
                changed |= mergeApplicationMetadata(projectDocument, libraryDocument);
            }

            if (changed) {
                write(projectDocument, projectManifest);
            }
        } catch (Exception exception) {
            LogUtil.w(TAG, "Failed to merge local library manifest entries: " + exception.getMessage());
        }
    }

    private static boolean mergeTopLevelEntries(Document projectDocument, Document libraryDocument) {
        Element projectManifest = projectDocument.getDocumentElement();
        Element libraryManifest = libraryDocument.getDocumentElement();
        Set<String> existingKeys = collectTopLevelKeys(projectManifest);
        Node applicationNode = firstDirectChild(projectManifest, "application");
        boolean changed = false;

        NodeList children = libraryManifest.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (!(child instanceof Element element)) {
                continue;
            }

            String tagName = element.getTagName();
            if (tagName.equals("queries")) {
                changed |= mergeQueries(projectDocument, projectManifest, element);
                continue;
            }

            if (!isSafeTopLevelTag(tagName)) {
                continue;
            }

            String key = keyFor(element);
            if (existingKeys.add(key)) {
                Node imported = projectDocument.importNode(element, true);
                projectManifest.insertBefore(imported, applicationNode);
                changed = true;
            }
        }

        return changed;
    }

    private static boolean mergeQueries(Document projectDocument, Element projectManifest, Element libraryQueries) {
        Element projectQueries = firstDirectElement(projectManifest, "queries");
        if (projectQueries == null) {
            projectQueries = projectDocument.createElement("queries");
            Node applicationNode = firstDirectChild(projectManifest, "application");
            projectManifest.insertBefore(projectQueries, applicationNode);
        }

        Set<String> existingQueryKeys = new HashSet<>();
        NodeList current = projectQueries.getChildNodes();
        for (int i = 0; i < current.getLength(); i++) {
            Node child = current.item(i);
            if (child instanceof Element element) {
                existingQueryKeys.add(keyFor(element));
            }
        }

        boolean changed = false;
        NodeList incoming = libraryQueries.getChildNodes();
        for (int i = 0; i < incoming.getLength(); i++) {
            Node child = incoming.item(i);
            if (child instanceof Element element && existingQueryKeys.add(keyFor(element))) {
                projectQueries.appendChild(projectDocument.importNode(element, true));
                changed = true;
            }
        }
        return changed;
    }

    private static boolean mergeApplicationMetadata(Document projectDocument, Document libraryDocument) {
        Element projectApplication = firstDirectElement(projectDocument.getDocumentElement(), "application");
        Element libraryApplication = firstDirectElement(libraryDocument.getDocumentElement(), "application");
        if (projectApplication == null || libraryApplication == null) {
            return false;
        }

        Set<String> existingKeys = new HashSet<>();
        NodeList current = projectApplication.getChildNodes();
        for (int i = 0; i < current.getLength(); i++) {
            Node child = current.item(i);
            if (child instanceof Element element && isSafeApplicationTag(element.getTagName())) {
                existingKeys.add(keyFor(element));
            }
        }

        boolean changed = false;
        NodeList incoming = libraryApplication.getChildNodes();
        for (int i = 0; i < incoming.getLength(); i++) {
            Node child = incoming.item(i);
            if (!(child instanceof Element element) || !isSafeApplicationTag(element.getTagName())) {
                continue;
            }

            String key = keyFor(element);
            if (existingKeys.add(key)) {
                projectApplication.appendChild(projectDocument.importNode(element, true));
                changed = true;
            }
        }
        return changed;
    }

    private static Set<String> collectTopLevelKeys(Element manifest) {
        Set<String> keys = new HashSet<>();
        NodeList children = manifest.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element element && isSafeTopLevelTag(element.getTagName())) {
                keys.add(keyFor(element));
            }
        }
        return keys;
    }

    private static boolean isSafeTopLevelTag(String tagName) {
        return tagName.equals("uses-permission")
                || tagName.equals("uses-permission-sdk-23")
                || tagName.equals("uses-feature")
                || tagName.equals("uses-library");
    }

    private static boolean isSafeApplicationTag(String tagName) {
        return tagName.equals("meta-data") || tagName.equals("uses-library");
    }

    private static String keyFor(Element element) {
        String name = element.getAttributeNS(ANDROID_NS, "name");
        if (!name.isEmpty()) {
            return element.getTagName() + ":" + name;
        }

        String glEsVersion = element.getAttributeNS(ANDROID_NS, "glEsVersion");
        if (!glEsVersion.isEmpty()) {
            return element.getTagName() + ":" + glEsVersion;
        }

        StringBuilder builder = new StringBuilder(element.getTagName());
        NamedNodeMap attributes = element.getAttributes();
        for (int i = 0; i < attributes.getLength(); i++) {
            Node attribute = attributes.item(i);
            builder.append('|').append(attribute.getNodeName()).append('=').append(attribute.getNodeValue());
        }
        return builder.toString();
    }

    private static Element firstDirectElement(Element parent, String tagName) {
        Node node = firstDirectChild(parent, tagName);
        return node instanceof Element element ? element : null;
    }

    private static Node firstDirectChild(Element parent, String tagName) {
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element element && element.getTagName().equals(tagName)) {
                return child;
            }
        }
        return null;
    }

    private static Document parse(File file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        setXmlAttributeIfSupported(factory, ACCESS_EXTERNAL_DTD);
        setXmlAttributeIfSupported(factory, ACCESS_EXTERNAL_SCHEMA);
        return factory.newDocumentBuilder().parse(file);
    }

    private static void write(Document document, File file) throws Exception {
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        setXmlAttributeIfSupported(transformerFactory, ACCESS_EXTERNAL_DTD);
        setXmlAttributeIfSupported(transformerFactory, ACCESS_EXTERNAL_STYLESHEET);
        var transformer = transformerFactory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.transform(new DOMSource(document), new StreamResult(file));
    }

    private static void setXmlAttributeIfSupported(DocumentBuilderFactory factory, String attribute) {
        try {
            factory.setAttribute(attribute, "");
        } catch (IllegalArgumentException ignored) {
            LogUtil.w(TAG, "XML parser does not support " + attribute);
        }
    }

    private static void setXmlAttributeIfSupported(TransformerFactory factory, String attribute) {
        try {
            factory.setAttribute(attribute, "");
        } catch (IllegalArgumentException ignored) {
            LogUtil.w(TAG, "XML transformer does not support " + attribute);
        }
    }
}
