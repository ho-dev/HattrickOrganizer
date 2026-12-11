package core.file.xml;

import core.util.ResourceUtils;
import module.nthrf.NtPlayersParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

public class NTPlayersParserTest {

    @Test
    void parsePlayerIdsTest() throws IOException {
        var xml = ResourceUtils.getResourceFileAsString("chpp/nationalprospectplayers/nationalprospectplayers.xml");
        var players = NtPlayersParser.parsePlayerIds(xml);
        assertThat(players).hasSize(296);
    }

}
