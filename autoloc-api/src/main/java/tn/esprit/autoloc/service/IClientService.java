package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.TopClientReservationsDTO;

import java.util.List;

public interface IClientService {

    Client create(Client client);

    Client findById(Long id);

    List<Client> findAll();

    List<TopClientReservationsDTO> topClientsParReservations();

    Client update(Long id, Client client);

    void deleteById(Long id);
}