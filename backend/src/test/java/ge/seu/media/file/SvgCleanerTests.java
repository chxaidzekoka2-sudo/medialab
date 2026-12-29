package ge.seu.media.file;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ge.seu.media.error.UploadException;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class SvgCleanerTests {

	private static String clean(String svg) {
		return new String(new SvgCleaner().clean(svg.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8);
	}

	@Test
	void keepsDrawingAndDropsEverythingActive() {
		var result = clean("""
				<?xml version="1.0" encoding="utf-8"?>
				<!DOCTYPE svg PUBLIC "-//W3C//DTD SVG 1.1//EN" "http://www.w3.org/Graphics/SVG/1.1/DTD/svg11.dtd" [
				  <!ENTITY ns_ai "http://ns.adobe.com/AdobeIllustrator/10.0/"> <!ENTITY secret SYSTEM "file:///c:/windows/win.ini">
				]>
				<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" xmlns:i="&ns_ai;"
				     viewBox="0 0 10 10" onload="alert(1)" i:extra="x">
				  <style>.a{fill:#042352}</style>
				  <style>@import url(https://evil.example/x.css);</style>
				  <defs><linearGradient id="g"><stop offset="0" stop-color="red"/></linearGradient></defs>
				  <script>alert(2)</script>
				  <foreignObject><iframe xmlns="http://www.w3.org/1999/xhtml" src="https://evil.example"/></foreignObject>
				  <image href="https://evil.example/a.png"/>
				  <a href="javascript:alert(3)"><path d="M0 0"/></a>
				  <animate attributeName="href" to="javascript:alert(4)"/>
				  <path class="a" id="p" d="M1 1L9 9" fill="url(#g)" OnClick="alert(5)" style="fill:url('https://evil.example/f')"/>
				  <use xlink:href="#p"/><use href="https://evil.example/s.svg#p"/>
				  <desc>&secret;</desc>
				</svg>""");

		for (var kept : new String[] { "viewBox=\"0 0 10 10\"", ".a{fill:#042352}", "M1 1L9 9", "url(#g)", "href=\"#p\"", "linearGradient" }) {
			assertTrue(result.contains(kept), kept + " in " + result);
		}
		for (var dropped : new String[] { "alert", "evil", "script", "foreignObject", "image", "animate", "onload", "DOCTYPE", "ns_ai", "fonts" }) {
			assertFalse(result.contains(dropped), dropped + " in " + result);
		}
	}

	@Test
	void rejectsWhatIsNotSvgAndEntityBombs() {
		for (var bad : new String[] { "text", "<html/>", "<svg/>", "<svg xmlns=\"http://www.w3.org/2000/svg\">", "" }) {
			assertThrows(UploadException.class, () -> clean(bad), bad);
		}
		var bomb = new StringBuilder("<!DOCTYPE svg [<!ENTITY a0 \"aaaaaaaaaa\">");
		for (int i = 1; i < 10; i++) {
			bomb.append("<!ENTITY a").append(i).append(" \"").append(("&a" + (i - 1) + ";").repeat(10)).append("\">");
		}
		bomb.append("]><svg xmlns=\"http://www.w3.org/2000/svg\"><desc>&a9;</desc></svg>");
		assertThrows(UploadException.class, () -> clean(bomb.toString()));
		assertThrows(UploadException.class,
				() -> clean("<svg xmlns=\"http://www.w3.org/2000/svg\">" + "<g>".repeat(5000) + "</g>".repeat(5000) + "</svg>"));
	}
}
