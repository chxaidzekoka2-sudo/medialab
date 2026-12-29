package ge.seu.media.file;

import ge.seu.media.error.UploadException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.util.Set;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

// SVG-ში კოდიც შეიძლება ეწეროს. ამიტომ ფაილი თავიდან იწყობა და მხოლოდ ხატვის ნაწილები გადადის.
@Component
class SvgCleaner {

	private static final String SVG = "http://www.w3.org/2000/svg";
	private static final String XLINK = "http://www.w3.org/1999/xlink";
	private static final int MAX_DEPTH = 100;

	private static final Set<String> ELEMENTS = Set.of("svg", "g", "defs", "symbol", "use", "title", "desc", "style",
			"path", "rect", "circle", "ellipse", "line", "polyline", "polygon", "text", "tspan",
			"linearGradient", "radialGradient", "stop", "clipPath", "mask", "pattern");

	byte[] clean(byte[] bytes) {
		try {
			var builder = builder();
			var source = builder.parse(new ByteArrayInputStream(bytes)).getDocumentElement();
			if (!SVG.equals(source.getNamespaceURI()) || !"svg".equals(source.getLocalName())) {
				throw UploadException.unsupportedFormat();
			}
			var target = builder.newDocument();
			target.appendChild(copy(source, target, 0));
			return write(target);
		}
		catch (SAXException e) {
			throw UploadException.unsupportedFormat();
		}
		catch (IOException | ParserConfigurationException | TransformerException e) {
			throw UploadException.damaged();
		}
	}

	// გარე ფაილს პარსერი არ კითხულობს.
	private static DocumentBuilder builder() throws ParserConfigurationException {
		var factory = DocumentBuilderFactory.newInstance();
		factory.setNamespaceAware(true);
		factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
		factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
		factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
		factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
		var builder = factory.newDocumentBuilder();
		builder.setEntityResolver((publicId, systemId) -> new InputSource(new StringReader("")));
		builder.setErrorHandler(null);
		return builder;
	}

	private static Element copy(Element source, Document target, int depth) {
		if (depth > MAX_DEPTH) {
			throw UploadException.damaged();
		}
		var result = target.createElementNS(SVG, source.getLocalName());
		var attributes = source.getAttributes();
		for (int i = 0; i < attributes.getLength(); i++) {
			copyAttribute(attributes.item(i), result);
		}
		for (var child = source.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child instanceof Element element) {
				var allowed = SVG.equals(element.getNamespaceURI()) && ELEMENTS.contains(element.getLocalName());
				if (allowed && !(element.getLocalName().equals("style") && !isSafe(element.getTextContent()))) {
					result.appendChild(copy(element, target, depth + 1));
				}
			}
			else if (child.getNodeType() == Node.TEXT_NODE || child.getNodeType() == Node.CDATA_SECTION_NODE) {
				result.appendChild(target.createTextNode(child.getNodeValue()));
			}
		}
		return result;
	}

	private static void copyAttribute(Node attribute, Element result) {
		var name = attribute.getLocalName();
		var value = attribute.getNodeValue();
		var namespace = attribute.getNamespaceURI();
		if (name.equals("href") && (namespace == null || XLINK.equals(namespace))) {
			// მხოლოდ ამავე ფაილის ნაწილზე მითითება.
			if (value.startsWith("#")) {
				result.setAttribute("href", value);
			}
		}
		else if (namespace == null && !name.toLowerCase().startsWith("on") && isSafe(value)) {
			result.setAttribute(name, value);
		}
	}

	// url() მხოლოდ ამავე ფაილის ნაწილზე; @import და დაშიფრული სიმბოლოები (\\) არ მიიღება.
	private static boolean isSafe(String value) {
		var text = value.toLowerCase().replaceAll("[\\s'\"]", "");
		return !text.contains("@") && !text.contains("\\") && !text.contains("javascript:")
				&& !text.replace("url(#", "").contains("url(");
	}

	private static byte[] write(Document document) throws TransformerException {
		var factory = TransformerFactory.newInstance();
		factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
		var transformer = factory.newTransformer();
		transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
		var output = new ByteArrayOutputStream();
		transformer.transform(new DOMSource(document), new StreamResult(output));
		return output.toByteArray();
	}
}
