package edu.mlia.bankrpc;

import edu.mlia.bankrpc.proto.*;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.inprocess.InProcessChannelBuilder;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {"grpc.server.port=-1","grpc.server.in-process-name=grpc-bank-test"})
class BankEndpointTest {
    @Test
    void servesAllFourRpcCalls() throws Exception {
        var channel = InProcessChannelBuilder.forName("grpc-bank-test").directExecutor().build();
        try {
            var client = CompteServiceGrpc.newBlockingStub(channel).withDeadlineAfter(5, TimeUnit.SECONDS);
            var record = CompteRequest.newBuilder().setSolde(120.5F).setDateCreation("2026-01-01").setType(TypeCompte.COURANT).build();
            var created = client.saveCompte(SaveCompteRequest.newBuilder().setCompte(record).build()).getCompte();
            var found = client.compteById(GetCompteByIdRequest.newBuilder().setId(created.getId()).build()).getCompte();
            assertEquals(created, found);
            assertEquals(1, client.allComptes(GetAllComptesRequest.getDefaultInstance()).getComptesCount());
            var totals = client.totalSolde(GetTotalSoldeRequest.getDefaultInstance()).getStats();
            assertEquals(1, totals.getCount());
            assertEquals(120.5F, totals.getSum());
            assertEquals(120.5F, totals.getAverage());
            var missing = assertThrows(StatusRuntimeException.class, () ->
                    client.compteById(GetCompteByIdRequest.newBuilder().setId("999").build()));
            assertEquals(Status.Code.NOT_FOUND, missing.getStatus().getCode());
        } finally {
            channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}
