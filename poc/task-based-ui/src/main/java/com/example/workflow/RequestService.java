package com.example.workflow;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RequestService {

    private final RequestRepository requestRepository;

    public RequestService(RequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    public List<Request> getAllRequests() {
        return requestRepository.findAll();
    }

    public Request getRequestById(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud no encontrada con ID: " + id));
    }

    public void createRequest(Request request) {
        // Lógica adicional antes de guardar, si es necesario
        requestRepository.save(request);
    }

    public void approveRequest(Long id) {
        Optional<Request> optionalRequest = requestRepository.findById(id);
        optionalRequest.ifPresent(request -> {
            request.setState("Approved");
            requestRepository.save(request);
        });
    }

    public void rejectRequest(Long id) {
        Optional<Request> optionalRequest = requestRepository.findById(id);
        optionalRequest.ifPresent(request -> {
            request.setState("Rejected");
            requestRepository.save(request);
        });
    }
}