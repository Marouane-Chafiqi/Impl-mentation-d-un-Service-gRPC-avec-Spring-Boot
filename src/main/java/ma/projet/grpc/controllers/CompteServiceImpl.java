package ma.projet.grpc.controllers;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import ma.projet.grpc.services.CompteService;
import ma.projet.grpc.stubs.*;
import net.devh.boot.grpc.server.service.GrpcService;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@GrpcService
public class CompteServiceImpl extends CompteServiceGrpc.CompteServiceImplBase {

    private final CompteService compteService;

    public CompteServiceImpl(CompteService compteService) {
        this.compteService = compteService;
    }

    // Entité JPA -> message gRPC (la classe Compte du proto et l'entité ont le même nom)
    private Compte toGrpc(ma.projet.grpc.entities.Compte c) {
        return Compte.newBuilder()
                .setId(c.getId())
                .setSolde(c.getSolde())
                .setDateCreation(c.getDateCreation())
                .setType(TypeCompte.valueOf(c.getType()))
                .build();
    }

    @Override
    public void allComptes(GetAllComptesRequest request, StreamObserver<GetAllComptesResponse> responseObserver) {
        List<Compte> comptes = compteService.findAllComptes().stream()
                .map(this::toGrpc)
                .collect(Collectors.toList());

        responseObserver.onNext(GetAllComptesResponse.newBuilder().addAllComptes(comptes).build());
        responseObserver.onCompleted();
    }

    @Override
    public void compteById(GetCompteByIdRequest request, StreamObserver<GetCompteByIdResponse> responseObserver) {
        ma.projet.grpc.entities.Compte compte = compteService.findCompteById(request.getId());
        if (compte == null) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription("Compte non trouvé : " + request.getId())
                    .asRuntimeException());
            return;
        }
        responseObserver.onNext(GetCompteByIdResponse.newBuilder().setCompte(toGrpc(compte)).build());
        responseObserver.onCompleted();
    }

    @Override
    public void totalSolde(GetTotalSoldeRequest request, StreamObserver<GetTotalSoldeResponse> responseObserver) {
        var comptes = compteService.findAllComptes();
        int count = comptes.size();
        float sum = 0;
        for (var c : comptes) {
            sum += c.getSolde();
        }
        float average = count > 0 ? sum / count : 0;

        SoldeStats stats = SoldeStats.newBuilder()
                .setCount(count)
                .setSum(sum)
                .setAverage(average)
                .build();

        responseObserver.onNext(GetTotalSoldeResponse.newBuilder().setStats(stats).build());
        responseObserver.onCompleted();
    }

    @Override
    public void saveCompte(SaveCompteRequest request, StreamObserver<SaveCompteResponse> responseObserver) {
        CompteRequest req = request.getCompte();

        var compte = new ma.projet.grpc.entities.Compte();
        compte.setSolde(req.getSolde());
        compte.setDateCreation(req.getDateCreation().isBlank()
                ? LocalDate.now().toString()
                : req.getDateCreation());
        compte.setType(req.getType().name());

        var saved = compteService.saveCompte(compte);

        responseObserver.onNext(SaveCompteResponse.newBuilder().setCompte(toGrpc(saved)).build());
        responseObserver.onCompleted();
    }
}
