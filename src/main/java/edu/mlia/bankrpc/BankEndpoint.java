package edu.mlia.bankrpc;

import edu.mlia.bankrpc.proto.*;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import java.time.DateTimeException;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
class BankEndpoint extends CompteServiceGrpc.CompteServiceImplBase {
    private final BankService service;
    BankEndpoint(BankService service) { this.service = service; }

    @Override
    public void allComptes(GetAllComptesRequest request, StreamObserver<GetAllComptesResponse> response) {
        complete(response, GetAllComptesResponse.newBuilder().addAllComptes(service.all()).build());
    }

    @Override
    public void compteById(GetCompteByIdRequest request, StreamObserver<GetCompteByIdResponse> response) {
        long identifier;
        try {
            identifier = Long.parseLong(request.getId());
            if (identifier <= 0) throw new NumberFormatException();
        } catch (NumberFormatException failure) {
            response.onError(Status.INVALID_ARGUMENT.withDescription("Identifiant invalide.").asRuntimeException());
            return;
        }
        service.find(identifier).ifPresentOrElse(
                account -> complete(response, GetCompteByIdResponse.newBuilder().setCompte(account).build()),
                () -> response.onError(Status.NOT_FOUND.withDescription("Compte introuvable.").asRuntimeException()));
    }

    @Override
    public void saveCompte(SaveCompteRequest request, StreamObserver<SaveCompteResponse> response) {
        try {
            if (!request.hasCompte()) throw new IllegalArgumentException();
            complete(response, SaveCompteResponse.newBuilder().setCompte(service.save(request.getCompte())).build());
        } catch (IllegalArgumentException | DateTimeException failure) {
            response.onError(Status.INVALID_ARGUMENT.withDescription("Données du compte invalides.").asRuntimeException());
        }
    }

    @Override
    public void totalSolde(GetTotalSoldeRequest request, StreamObserver<GetTotalSoldeResponse> response) {
        complete(response, GetTotalSoldeResponse.newBuilder().setStats(service.total()).build());
    }

    private static <T> void complete(StreamObserver<T> response, T value) {
        response.onNext(value);
        response.onCompleted();
    }
}
