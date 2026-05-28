package com.sto.manager.service;


import com.sto.manager.dto.VinResponseDto;
import com.sto.manager.dto.VinResultDto;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class VinDecoderService {

    private final RestTemplate restTemplate = new RestTemplate();

    public VinResultDto decodeVin(String vin) {

        String url = "https://vpic.nhtsa.dot.gov/api/vehicles/DecodeVinValues/" + vin + "?format=json";

        try {
            VinResponseDto response = restTemplate.getForObject(url, VinResponseDto.class);

            if (response != null && response.getResults() != null && !response.getResults().isEmpty()) {
                VinResultDto carData = response.getResults().get(0);

                if (carData.getMake() == null || carData.getMake().isEmpty()) {
                    throw new RuntimeException("Не вдалося розпізнати VIN-код. Перевірте правильність введення.");
                }

                return carData;
            }
        } catch (Exception e) {
            throw new RuntimeException("Помилка при зверненні до сервісу VIN-декодеру: " + e.getMessage());
        }

        throw new RuntimeException("VIN-код не знайдено в глобальній базі даних.");
    }
}
