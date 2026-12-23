package ge.seu.media.file;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import org.springframework.core.io.Resource;

// ფაილებთან ერთადერთი კარი: სხვა საცავზე გადასასვლელად მხოლოდ ეს იცვლება.
public interface FileStorage {

	void save(String name, InputStream content) throws IOException;

	Optional<Resource> find(String name);
}
