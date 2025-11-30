import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ClientContextTest {

    @Test // Tests the connection field
    void connectionSetAndGetWork() {
        ClientConnection dummy = null;
        ClientContext.setConnection(dummy);
        assertNull(ClientContext.getConnection());
    }

    @Test // Tests the cash fields
    void cashSetAndGetWork() {
        ClientContext.setCash(250);
        assertEquals(250, ClientContext.getCash());

        ClientContext.setCash(100);
        assertEquals(100, ClientContext.getCash());
    }

    @Test // Tests the total winning
    void totalWinningsSetAndGetWork() {
        ClientContext.setTotalWinnings(0);
        assertEquals(0, ClientContext.getTotalWinnings());

        ClientContext.setTotalWinnings(75);
        assertEquals(75, ClientContext.getTotalWinnings());
    }
}