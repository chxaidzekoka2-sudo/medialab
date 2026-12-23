package ge.seu.media.file;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
public class DiskFileStorage implements FileStorage {

	private final Path root;

	public DiskFileStorage(@Value("${app.storage-dir}") String directory) throws IOException {
		this.root = Files.createDirectories(Path.of(directory).toAbsolutePath().normalize());
	}

	// სახელს ყოველთვის სერვერი ქმნის ან კონტროლერი ამოწმებს; მომხმარებლის სახელი გზად არ გამოიყენება.
	@Override
	public void save(String name, InputStream content) throws IOException {
		Files.copy(content, root.resolve(name));
	}

	@Override
	public Optional<Resource> find(String name) {
		var path = root.resolve(name);
		return Files.isRegularFile(path) ? Optional.of(new FileSystemResource(path)) : Optional.empty();
	}
}
