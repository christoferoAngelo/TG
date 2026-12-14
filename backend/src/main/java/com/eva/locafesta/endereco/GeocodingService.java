package com.eva.locafesta.endereco;


import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;

@Service
public class GeocodingService {

    /**
     * Preenche automaticamente a latitude e longitude no EnderecoDTO
     * se elas já não tiverem sido enviadas pelo frontend.
     */
    public record Coordenada(double latitude, double longitude) {}

    public record Localidade(String cidade, String estado, String rotulo) {}

    /** Localiza um destino livre, como cidade, para ordenar sugestões por distância. */
    public Optional<Coordenada> localizar(String texto) {
        if (texto == null || texto.isBlank()) {
            return Optional.empty();
        }
        String consulta = texto.trim();
        if (!consulta.toLowerCase().contains("brasil")) {
            consulta = consulta + ", Brasil";
        }
        return consultarNominatim(consulta).map(p -> new Coordenada(p[0], p[1]));
    }

    /** Cidade real de uma coordenada. Não usa o anúncio mais próximo. */
    public Optional<Localidade> reverso(double latitude, double longitude) {
        try {
            String url = "https://nominatim.openstreetmap.org/reverse?format=jsonv2&addressdetails=1&accept-language=pt-BR&lat="
                    + latitude + "&lon=" + longitude;
            JsonNode root = consultarJson(url);
            if (root == null || root.get("address") == null) {
                return Optional.empty();
            }
            JsonNode address = root.get("address");
            String cidade = primeiroTexto(address, "city", "town", "municipality", "village");
            if (cidade == null || cidade.isBlank()) {
                return Optional.empty();
            }
            String estado = siglaEstado(address);
            String rotulo = estado == null || estado.isBlank() ? cidade : cidade + ", " + estado;
            return Optional.of(new Localidade(cidade, estado, rotulo));
        } catch (Exception e) {
            System.err.println("Falha ao identificar a cidade da localização: " + e.getMessage());
            return Optional.empty();
        }
    }

    public void preencherCoordenadas(EnderecoDTO dto) {
        // Se o frontend já mandou as coordenadas (ex: via GPS do celular), não fazemos nada!
        if (dto == null || (dto.getLatitude() != null && dto.getLongitude() != null)) {
            return;
        }

        consultarNominatim(String.format("%s, %s, %s, %s, Brasil",
                dto.getLogradouro(), dto.getNumero(), dto.getCidade(), dto.getEstado()))
                .ifPresent(ponto -> {
                    dto.setLatitude(ponto[0]);
                    dto.setLongitude(ponto[1]);
                });
    }

    private Optional<double[]> consultarNominatim(String consulta) {
        try {
            String url = "https://nominatim.openstreetmap.org/search?format=json&limit=1&q="
                    + consulta.replace(" ", "+");
            JsonNode root = consultarJson(url);
            if (root != null && root.isArray() && root.size() > 0) {
                JsonNode location = root.get(0);
                return Optional.of(new double[] {
                        location.get("lat").asDouble(),
                        location.get("lon").asDouble()
                });
            }
        } catch (Exception e) {
            System.err.println("Falha ao buscar coordenadas do endereço: " + e.getMessage());
        }
        return Optional.empty();
    }

    private JsonNode consultarJson(String url) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", "LocaFesta-App/1.0");
        HttpEntity<String> entity = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
        if (response.getBody() == null) {
            return null;
        }
        return new ObjectMapper().readTree(response.getBody());
    }

    private static String primeiroTexto(JsonNode node, String... campos) {
        for (String campo : campos) {
            JsonNode valor = node.get(campo);
            if (valor != null && !valor.asText("").isBlank()) {
                return valor.asText();
            }
        }
        return null;
    }

    private static String siglaEstado(JsonNode address) {
        String iso = address.path("ISO3166-2-lvl4").asText("");
        int traco = iso.lastIndexOf('-');
        if (traco >= 0 && traco < iso.length() - 1) {
            return iso.substring(traco + 1);
        }
        return switch (address.path("state").asText("")) {
            case "Acre" -> "AC";
            case "Alagoas" -> "AL";
            case "Amapá" -> "AP";
            case "Amazonas" -> "AM";
            case "Bahia" -> "BA";
            case "Ceará" -> "CE";
            case "Distrito Federal" -> "DF";
            case "Espírito Santo" -> "ES";
            case "Goiás" -> "GO";
            case "Maranhão" -> "MA";
            case "Mato Grosso" -> "MT";
            case "Mato Grosso do Sul" -> "MS";
            case "Minas Gerais" -> "MG";
            case "Pará" -> "PA";
            case "Paraíba" -> "PB";
            case "Paraná" -> "PR";
            case "Pernambuco" -> "PE";
            case "Piauí" -> "PI";
            case "Rio de Janeiro" -> "RJ";
            case "Rio Grande do Norte" -> "RN";
            case "Rio Grande do Sul" -> "RS";
            case "Rondônia" -> "RO";
            case "Roraima" -> "RR";
            case "Santa Catarina" -> "SC";
            case "São Paulo" -> "SP";
            case "Sergipe" -> "SE";
            case "Tocantins" -> "TO";
            default -> "";
        };
    }
}