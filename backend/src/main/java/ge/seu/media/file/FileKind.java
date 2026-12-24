package ge.seu.media.file;

// ზღვრები BRD-ის „ფაილების ზღვრები“-დან. DOCUMENT: წესები და სარედაქციო პოლიტიკა (TD-18.8).
public enum FileKind {
	COVER(5, 1200, false), NEWS(5, 1200, false), PHOTO(10, 1600, true), PDF(50, 0, false), DOCUMENT(10, 0, false), LOGO(1, 0, false);

	private final long maxBytes;
	private final int minPixels;
	private final boolean longSide;

	FileKind(int maxMegabytes, int minPixels, boolean longSide) {
		this.maxBytes = maxMegabytes * 1024L * 1024L;
		this.minPixels = minPixels;
		this.longSide = longSide;
	}

	long maxBytes() {
		return maxBytes;
	}

	boolean isPdf() {
		return this == PDF || this == DOCUMENT;
	}

	// სიახლეებს, დოკუმენტებს და განყოფილებებს მხოლოდ ადმინი მართავს.
	boolean adminOnly() {
		return this == NEWS || this == DOCUMENT || this == LOGO;
	}

	// ყდას სიგანე ეთვლება, ფოტოს გრძელი მხარე.
	boolean isLargeEnough(int width, int height) {
		return (longSide ? Math.max(width, height) : width) >= minPixels;
	}
}
