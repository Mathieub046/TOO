package mobility;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import mobility.logging.EventLogger;
import mobility.logging.FileEventLogger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class FileEventLoggerTest {
    @Test
    void writesInfo(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("test.log");
        EventLogger logger = new FileEventLogger(file);
        logger.logInfo("Rental accepted");
        String content = Files.readString(file);
        assertTrue(content.contains("INFO"));
        assertTrue(content.contains("Rental accepted"));
        logger.logError("Rental refused");
        assertEquals(2, Files.readAllLines(file).size());
        assertTrue(Files.readString(file).contains("ERROR - Rental refused"));
    }
}