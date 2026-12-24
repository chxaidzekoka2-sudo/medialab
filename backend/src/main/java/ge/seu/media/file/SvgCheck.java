package ge.seu.media.file;

import ge.seu.media.error.UploadException;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

// SVG ლოგო ინახება ისე, როგორც არის, ამიტომ აქტიური შიგთავსი (სკრიპტი, მოვლენა, გარე ბმული) არ დაიშვება.
final class SvgCheck {

	private static final Pattern START = Pattern.compile("^\\uFEFF?\\s*(<\\?xml[^>]*>\\s*)?(<!--.*?-->\\s*)*(<!DOCTYPE[^>]*>\\s*)?<svg[\\s>]",
			Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
	private static final Pattern ACTIVE = Pattern.compile(
			"<script|<foreignObject|<!ENTITY|javascript:|\\son[a-z]+\\s*=|(href|src)\\s*=\\s*[\"']\\s*(https?:|//|data:text)",
			Pattern.CASE_INSENSITIVE);

	private SvgCheck() {
	}

	static boolean isSvg(byte[] bytes) {
		var head = new String(bytes, 0, Math.min(bytes.length, 4096), StandardCharsets.UTF_8);
		return START.matcher(head).find();
	}

	static void check(byte[] bytes) {
		var text = new String(bytes, StandardCharsets.UTF_8);
		if (ACTIVE.matcher(text).find() || !text.contains("</svg>")) {
			throw UploadException.unsupportedFormat();
		}
	}
}
